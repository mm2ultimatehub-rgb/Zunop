import EmailParser, { type Email } from 'postal-mime';
import { createMimeMessage, Mailbox } from 'mimetext/browser';
import { EmailMessage } from 'cloudflare:email';

type MailEnv = Env & {
	SENDER_NAME: string;
	FORWARD_TO_EMAIL: string;
	REPLY_TO_EMAIL: string;
	SECRET_BOUNCE_MAIL_SUBJECT: string;
	SECRET_BOUNCE_MAIL_BODY: string;
	SECRET: string;
	SECRET_RECIPIENTS?: string;
	DROP_REGEX?: string;
};

const hasSecretString = (email: Email, env: MailEnv) => {
	const subject = (email.subject || '').toLowerCase();
	const bodyHtml = (email.html || '').toLowerCase();
	const bodyText = (email.text || '').toLowerCase();
	const secret = env.SECRET.trim().toLowerCase();

	return subject.includes(secret) || bodyHtml.includes(secret) || bodyText.includes(secret);
};

const parseList = (value: string | undefined) =>
	(value || '')
		.split(',')
		.map((item) => item.trim().toLowerCase())
		.filter(Boolean);

const createDropRegex = (value: string | undefined) => {
	const pattern = value?.trim();
	if (!pattern) return undefined;

	const match = pattern.match(/^\/(.+)\/([dgimsuvy]*)$/);
	if (match) return new RegExp(match[1], match[2]);

	return new RegExp(pattern, 'i');
};

const matchesDropRegex = (message: ForwardableEmailMessage, email: Email, env: MailEnv) => {
	const dropRegex = createDropRegex(env.DROP_REGEX);
	if (!dropRegex) return false;

	const haystack = [message.from, message.to, email.from?.address, email.subject, email.html, email.text]
		.filter((value): value is string => Boolean(value))
		.join('\n')
		.normalize();

	return dropRegex.test(haystack);
};

const sendSecretBounce = async (message: ForwardableEmailMessage, env: MailEnv) => {
	const reply = createMimeMessage();
	const messageId = message.headers.get('message-id')?.trim() || '';

	reply.setSender({ name: env.SENDER_NAME, addr: message.to });
	reply.setRecipient({ addr: message.from });

	if (messageId) {
		reply.setHeader('In-Reply-To', messageId);
		reply.setHeader('References', messageId);
	}

	reply.setHeader('Reply-To', new Mailbox(env.REPLY_TO_EMAIL));

	reply.setSubject(env.SECRET_BOUNCE_MAIL_SUBJECT);
	reply.addMessage({ contentType: 'text/html', data: env.SECRET_BOUNCE_MAIL_BODY });

	await message.reply(new EmailMessage(message.to, message.from, reply.asRaw()));
};

export default {
	async email(message, env, ctx) {
		const parser = new EmailParser();
		const raw = new Response(message.raw);
		const email = await parser.parse(await raw.arrayBuffer());

		if (matchesDropRegex(message, email, env)) return;

		const requiresSecret = parseList(env.SECRET_RECIPIENTS).includes(message.to.toLowerCase());
		if (requiresSecret && !hasSecretString(email, env)) return await sendSecretBounce(message, env);

		await message.forward(env.FORWARD_TO_EMAIL);
	},
} satisfies ExportedHandler<MailEnv>;
