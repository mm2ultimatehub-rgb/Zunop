<script lang="ts">
	import { onMount } from 'svelte';

	let invoice = {
		id: '',
		currency: '€',
		date: new Date().toLocaleDateString(undefined, {
			year: 'numeric',
			month: 'long',
			day: 'numeric'
		})
	};

	let sender = {
		name: '',
		address: {
			line1: '',
			line2: ''
		},
		service: {
			description:
				'Contributions to development, testing, documentation, infrastructure, design, or community support.',
			amount: 100
		},
		notes: 'VAT or tax, if applicable, is included in the total amount.'
	};

	let recipient = {
		name: 'ReVanced',
		address: {
			line1: '1621 Central Ave',
			line2: 'Cheyenne, Wyoming, 82001 United States'
		}
	};

	let isInitialized = false;

	$: if ((sender || invoice) && isInitialized) {
		saveToStorage();
	}

	function saveToStorage() {
		if (typeof localStorage !== 'undefined') {
			localStorage.setItem('invoice', JSON.stringify({ invoice, sender }));
		}
	}

	function loadFromStorage() {
		if (typeof localStorage !== 'undefined') {
			const saved = localStorage.getItem('invoice');
			if (saved) {
				try {
					return JSON.parse(saved);
				} catch (e) {
					console.warn('Failed to parse saved sender data:', e);
				}
			}
		}
		return null;
	}

	onMount(() => {
		const data = loadFromStorage();
		if (data) {
			sender = { ...sender, ...data.sender };
			invoice = { ...invoice, ...data.invoice };
		}
		invoice.id = Math.random().toString(36).substring(2, 10).toUpperCase();

		// Allow reactive saving after initial load
		isInitialized = true;
	});
</script>

<svelte:head>
	<title>ReVanced Invoice by {sender.name} ({invoice.date})</title>
</svelte:head>

<main>
	<header>
		<img alt="ReVanced logo" src="logo.svg" />
		<div class="vertical">
			<h1>ReVanced Invoice</h1>
			<p>
				#<b><input id="invoice-id" bind:value={invoice.id} /></b>
			</p>
		</div>
	</header>

	<section class="horizontal">
		<div class="vertical">
			<h2>On {invoice.date}</h2>
			<input placeholder="Name" bind:value={sender.name} />
			<input
				placeholder="Street number & Street"
				bind:value={sender.address.line1}
			/>
			<input
				placeholder="City, Town, ZIP / Postal Code & Country"
				bind:value={sender.address.line2}
			/>
		</div>
		<div class="vertical">
			<h2>Billed</h2>
			<p>{recipient.name}</p>
			<p>{recipient.address.line1}</p>
			<p>{recipient.address.line2}</p>
		</div>
	</section>
	<section class="vertical">
		<h2>
			<input
				on:input={({ target }) => {
					const input = target as HTMLInputElement;
					input.style.width = input.value.length + 'ch';
				}}
				id="sender-service-amount"
				bind:value={sender.service.amount}
			/>
			<b>{invoice.currency}</b> since the last invoice for
		</h2>
		<textarea
			placeholder="Description of services"
			bind:value={sender.service.description}
		></textarea>
	</section>
	<section class="vertical">
		{#if sender.notes.length > 0}
			<h2>Notes</h2>
		{/if}
		<textarea
			placeholder="Additional notes or comments (e.g., tax information)"
			bind:value={sender.notes}
		></textarea>
	</section>
	<button on:click={() => window.print()}>Print</button>
</main>

<style lang="scss">
	section {
		div {
			flex: 1;
		}
	}
	.vertical {
		gap: 0.25rem;
		display: flex;
		flex-direction: column;
		align-items: flex-start;

		@media print {
			gap: 0;
		}
	}
	.horizontal {
		gap: 2rem;
		display: flex;
		flex-direction: row;
		justify-content: space-between;

		@media (max-width: 700px) {
			flex-direction: column;
		}
	}
	:root {
		background: rgb(26, 25, 31);
		color: rgb(172, 193, 210);
		font-family: sans-serif;
		-webkit-print-color-adjust: exact; /* Chrome, Safari */
		print-color-adjust: exact; /* Firefox, modern browsers */
	}

	@page {
		margin: 0;
	}

	input,
	textarea {
		width: -webkit-fill-available;
		background: rgb(36, 36, 42);
		color: inherit;
		border-radius: 10px;
		font-size: inherit;
		font-weight: inherit;
		font-family: inherit;
		outline: none;
		border: none;
		overflow: hidden;
		padding: 0.75rem;

		@media print {
			padding: 0.25rem;
		}

		&:hover {
			outline: 1px solid rgb(58, 58, 66);
		}

		&:focus {
			outline: 1px solid rgb(158, 213, 255);
		}

		@media print {
			border: none;
			outline: none;
			background: transparent;

			&:hover,
			&:focus {
				outline: none;
			}
		}
	}

	textarea {
		resize: vertical;

		@media print {
			resize: none;
		}
		&:after {
			content: 'dd"';
			position: absolute;
			font-size: 24px;
			color: #888;
			top: 8px; /* adjust vertical alignment */
		}

		&:before {
			left: 4px;
		}

		&:after {
			right: 4px;
		}
	}

	p {
		white-space: break-spaces;
		margin: 0;
	}

	#sender-service-amount {
		min-width: 1ch;
		width: 3ch;
	}
	#invoice-id {
		min-width: 1ch;
		width: 20ch;
	}
	b {
		color: rgb(158, 213, 255);
	}

	h1,
	h2 {
		margin: 0;
		color: white;
	}

	h2 {
		&:after {
			content: '';
			display: block;
			width: 100%;
			height: 1px;
			background: rgb(55, 62, 78);
			margin-top: 0.25rem;
			margin-bottom: 0.5rem;
		}
	}

	header {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 1rem;

		img {
			max-height: 5rem;
		}
	}

	main {
		max-width: 700px;
		margin: 0 auto;
		padding: 3rem;
		display: flex;
		flex-direction: column;
		gap: 3rem;
	}

	button {
		border-radius: 100px;
		width: min-content;
		font-weight: bold;
		white-space: nowrap;
		background: transparent;
		color: rgb(158, 213, 255);
		border: none;
		padding: 16px 16px;
		cursor: pointer;

		&:hover {
			filter: brightness(95%);
		}
	}

	@media print {
		button {
			display: none;
		}
	}
</style>
