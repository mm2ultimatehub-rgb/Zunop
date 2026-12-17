// This is a simplified example config file for quickstart
// Some not frequently used features are omitted/commented out here
// For a full-featured example, please refer to `uptime.config.full.ts`

// Don't edit this line
import { MaintenanceConfig, PageConfig, WorkerConfig } from './types/config'

const pageConfig: PageConfig = {
  title: 'ReVanced Status',
  links: [
    { link: 'https://revanced.app', label: 'Website', highlight: true },
    { link: 'https://github.com/revanced', label: 'GitHub' },
    { link: 'https://twitter.com/revancedapp', label: 'Twitter' },
    { link: 'https://revanced.app/discord', label: 'Discord', highlight: true },
    { link: 'https://www.reddit.com/r/revancedapp', label: 'Reddit' },
    { link: 'https://t.me/app_revanced', label: 'Telegram' },
    { link: 'https://www.youtube.com/@ReVanced', label: 'YouTube' },
  ],
}

const workerConfig: WorkerConfig = {
  monitors: [
    {
      id: 'revanced_api',
      name: 'ReVanced API',
      method: 'HEAD',
      target: 'https://api.revanced.app/v4/ping',
      tooltip: 'API server for ReVanced',
      expectedCodes: [204],
    },
  ],
  notification: {
    webhook: {
      url: require('process').env.DISCORD_WEBHOOK_URL || '',
      method: 'POST',
      payloadType: 'json',
      payload: {
        embeds: [
          {
            title: 'ReVanced server status',
            url: 'https://status.revanced.app',
            description: '$MSG',
            color: 5150960,
            fields: [],
            footer: {
              text: 'ReVanced',
              icon_url:
                'https://cdn.discordapp.com/attachments/1095487869923119144/1115436493050224660/revanced-logo.png?ex=66148b2f&is=6602162f&hm=611824ccb1a0f9790a1d42e004f88ee1386fb973b57c3d8a7eba0b3ec182d04b&',
            },
            timestamp: '$TIMESTAMP',
            thumbnail: {
              url: 'https://cdn.discordapp.com/attachments/1095487869923119144/1115436493050224660/revanced-logo.png?ex=66148b2f&is=6602162f&hm=611824ccb1a0f9790a1d42e004f88ee1386fb973b57c3d8a7eba0b3ec182d04b&',
            },
          },
        ],
      },
    },
  },
}

// You can define multiple maintenances here
// During maintenance, an alert will be shown at status page
// Also, related downtime notifications will be skipped (if any)
// Of course, you can leave it empty if you don't need this feature

const maintenances: MaintenanceConfig[] = []

// Don't edit this line
export { maintenances, pageConfig, workerConfig }
