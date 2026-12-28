import { test, expect } from '@playwright/test';

test('home page loads without console errors', async ({ page }) => {
  const errors: string[] = [];
  page.on('pageerror', (e) => errors.push(e.message));
  const res = await page.goto('./');
  expect(res?.ok()).toBeTruthy();
  await expect(page).toHaveTitle(/brain.arcade/i);
  expect(errors).toEqual([]);
});
