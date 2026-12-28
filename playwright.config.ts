import { defineConfig } from '@playwright/test';

// Point BASE_URL at the web build you want to test (default: the GitHub Pages site).
export default defineConfig({
  testDir: './e2e',
  use: { baseURL: process.env.BASE_URL ?? 'https://drabdo1990.github.io/brain-arcade/' },
  projects: [{ name: 'chromium', use: { browserName: 'chromium' } }],
});
