import { expect, test } from '@playwright/test';

function futureDateIso(daysAhead: number): string {
  const d = new Date();
  d.setDate(d.getDate() + daysAhead);
  return d.toISOString().slice(0, 10);
}

test('full user flow: home -> login -> charter request -> logout', async ({ page }) => {
  // 1. Open home page and navigate to login
  await page.goto('/');
  await expect(page.getByRole('heading', { name: /Аналитика и управление флотом/i })).toBeVisible();
  await expect(page.getByRole('link', { name: 'Войти', exact: true })).toBeVisible();
  await expect(page.getByRole('link', { name: 'Админ-панель' })).toHaveCount(0);

  await page.getByRole('link', { name: 'Войти', exact: true }).click();
  await expect(page).toHaveURL(/\/login$/);

  // 2. Log in with valid demo USER credentials and verify UI changes
  await page.locator('#login-username').fill('user');
  await page.locator('#login-password').fill('user123');
  await page.getByRole('button', { name: 'Войти' }).click();

  await expect(page.getByRole('link', { name: 'Войти', exact: true })).toHaveCount(0);
  await expect(page.getByText('Иван Петров')).toBeVisible();
  await expect(page.getByRole('button', { name: /Выйти \(user\)/i })).toBeVisible();
  await expect(page.getByRole('link', { name: 'Админ-панель' })).toHaveCount(0);

  // 3. Execute main business scenario: create a charter request and check history
  await page.getByRole('link', { name: 'Личный кабинет' }).click();
  await expect(page).toHaveURL(/\/charters$/);

  const uniqueRouteTo = `DXB`;
  const depDate = futureDateIso(21);
  await page.locator('#ch-date').fill(depDate);
  await page.locator('#ch-pax').fill('25');
  await page.locator('#ch-cargo').fill('1.2');
  await page.locator('#ch-from').fill('MSQ');
  await page.locator('#ch-to').fill(uniqueRouteTo);
  await page.locator('#ch-notes').fill('Playwright E2E charter test');
  await page.getByRole('button', { name: 'Отправить заявку' }).click();

  await expect(page.getByText(/Заявка на чартер успешно создана/i)).toBeVisible();
  const createdRow = page.locator('tbody tr', { hasText: `MSQ → ${uniqueRouteTo}` }).first();
  await expect(createdRow).toBeVisible();
  await expect(createdRow).toContainText(depDate);
  await expect(createdRow).toContainText('Ожидает');

  // Clean up test charter via cancel button
  await createdRow.getByRole('button', { name: 'Отменить' }).click();
  await expect(page.getByText(/Заявка отменена/i)).toBeVisible();

  // 4. Logout and verify UI resets to anonymous state
  await page.getByRole('button', { name: /Выйти \(user\)/i }).click();
  await expect(page.getByRole('link', { name: 'Войти', exact: true })).toBeVisible();
  await expect(page.getByRole('link', { name: 'Личный кабинет' })).toHaveCount(0);
});
