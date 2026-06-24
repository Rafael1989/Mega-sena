/**
 * Auto-Jogar Mega Sena — Playwright (conecta ao browser já aberto)
 * ─────────────────────────────────────────────────────────────────
 * 1. Fecha o Chrome
 * 2. Abre com debugging:
 *    chrome.exe --remote-debugging-port=9222
 * 3. Navega para http://localhost:4200 e faz login
 * 4. Corre: node auto-jogar.js
 */

const { chromium } = require('playwright');

const LOTTERY_URL      = 'http://localhost:4200/lottery';
const CDP_URL          = 'http://localhost:9222';
const API_TIMEOUT_MS   = 10_000;
const DELAY_SORTEAR_MS = 200;

(async () => {
  // Conectar ao Chrome já aberto
  let browser;
  try {
    browser = await chromium.connectOverCDP(CDP_URL);
    console.log('✅ Conectado ao browser existente');
  } catch {
    console.error(`❌ Não foi possível conectar em ${CDP_URL}`);
    console.error('   Abre o Chrome com: chrome.exe --remote-debugging-port=9222');
    process.exit(1);
  }

  // Usar a aba já aberta (primeira contexto/página)
  const contexts = browser.contexts();
  const page = contexts[0]?.pages()[0];
  if (!page) { console.error('❌ Nenhuma aba encontrada'); process.exit(1); }

  // Navegar para a página de loteria se necessário
  if (!page.url().includes('/lottery')) {
    await page.goto(LOTTERY_URL);
  }
  console.log(`📄 Página atual: ${page.url()}`);

  // ── Loop de apostas ───────────────────────────────────────────
  let tentativas = 0;
  const inicio   = Date.now();
  console.log('🎲 Iniciando apostas automáticas...\n');

  while (true) {
    // 1 — Clicar em "Sortear"
    await page.getByRole('button', { name: /Sortear/i }).click();
    await page.waitForTimeout(DELAY_SORTEAR_MS);

    // 2 — Clicar em "Conferir Aposta"
    await page.getByRole('button', { name: /Conferir/i }).click();
    tentativas++;

    // 3 — Aguardar resultado
    await page.waitForSelector('.result-card', { timeout: API_TIMEOUT_MS });

    // 4 — Verificar se ganhou
    const ganhou = await page.locator('.result-card--winner').count() > 0;
    const seg    = ((Date.now() - inicio) / 1000).toFixed(1);

    if (ganhou) {
      console.log(`\n🎉 GANHEI na tentativa ${tentativas.toLocaleString('pt-BR')} (${seg}s)!`);
      const nums = await page.locator('.result-card--winner .chip').allTextContents();
      console.log(`   Números: ${nums.join(' - ')}`);
      break;
    }

    if (tentativas % 20 === 0) {
      process.stdout.write(`\r⏳ ${tentativas.toLocaleString('pt-BR')} tentativas · ${seg}s`);
    }
  }

  await browser.close();
})();

