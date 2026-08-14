import { defineStore } from 'pinia';

export const CURRENCY_CONFIG = [
  { code: 'USD', symbol: '$', defaultRate: 1.0, label: 'USD ($)', flag: '🇺🇸' },
  { code: 'EUR', symbol: '€', defaultRate: 0.92, label: 'EUR (€)', flag: '🇪🇺' },
  { code: 'GBP', symbol: '£', defaultRate: 0.79, label: 'GBP (£)', flag: '🇬🇧' },
  { code: 'CAD', symbol: 'CA$', defaultRate: 1.36, label: 'CAD ($)', flag: '🇨🇦' },
  { code: 'AUD', symbol: 'AU$', defaultRate: 1.52, label: 'AUD ($)', flag: '🇦🇺' },
  { code: 'JPY', symbol: '¥', defaultRate: 155.0, label: 'JPY (¥)', flag: '🇯🇵' },
];

export const CURRENCIES = CURRENCY_CONFIG;

const KEY_CURRENCY = 'peaffee-currency';
const KEY_RATES_CACHE = 'peaffee-rates-cache';
const CACHE_TTL_MS = 6 * 60 * 60 * 1000; // Cache for 6 hours

export const useCurrencyStore = defineStore('currency', {
  state: () => {
    let initialRates = { USD: 1.0, EUR: 0.92, GBP: 0.79, CAD: 1.36, AUD: 1.52, JPY: 155.0 };
    try {
      const cached = JSON.parse(localStorage.getItem(KEY_RATES_CACHE) || '{}');
      if (cached && cached.rates) {
        initialRates = { ...initialRates, ...cached.rates };
      }
    } catch {
      // ignore
    }

    return {
      currency: localStorage.getItem(KEY_CURRENCY) || 'USD',
      rates: initialRates,
      lastUpdated: null,
      isLive: false,
    };
  },
  getters: {
    current(state) {
      const conf = CURRENCY_CONFIG.find((c) => c.code === state.currency) || CURRENCY_CONFIG[0];
      const rate = state.rates[conf.code] || conf.defaultRate;
      return { ...conf, rate };
    },
  },
  actions: {
    setCurrency(code) {
      if (CURRENCY_CONFIG.some((c) => c.code === code)) {
        this.currency = code;
        localStorage.setItem(KEY_CURRENCY, code);
      }
    },

    /**
     * Silently fetch real-time exchange rates from open exchange API with local caching.
     */
    async fetchLiveRates() {
      // Check cache freshness
      try {
        const cached = JSON.parse(localStorage.getItem(KEY_RATES_CACHE) || '{}');
        const isFresh = cached?.timestamp && (Date.now() - cached.timestamp < CACHE_TTL_MS);
        if (isFresh && cached.rates) {
          this.rates = { ...this.rates, ...cached.rates };
          this.lastUpdated = new Date(cached.timestamp);
          this.isLive = true;
          return;
        }
      } catch {
        // proceed to fetch
      }

      try {
        const res = await fetch('https://open.er-api.com/v6/latest/USD');
        if (!res.ok) return;
        const data = await res.json();
        if (data && data.rates) {
          const newRates = {};
          CURRENCY_CONFIG.forEach((c) => {
            if (data.rates[c.code]) {
              newRates[c.code] = data.rates[c.code];
            }
          });

          this.rates = { ...this.rates, ...newRates };
          this.lastUpdated = new Date();
          this.isLive = true;

          localStorage.setItem(KEY_RATES_CACHE, JSON.stringify({
            timestamp: Date.now(),
            rates: newRates,
          }));
        }
      } catch {
        // Fallback gracefully to default baseline rates
      }
    },

    format(cents) {
      if (cents == null || isNaN(cents)) return '$0.00 USD';
      const curr = this.current;
      const baseUsd = cents / 100;
      const converted = baseUsd * curr.rate;
      if (curr.code === 'JPY') {
        return `${curr.symbol}${Math.round(converted).toLocaleString()} JPY`;
      }
      return `${curr.symbol}${converted.toFixed(2)} ${curr.code}`;
    },
  },
});
