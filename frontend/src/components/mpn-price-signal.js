import { LitElement, html, css } from 'lit';
import { sendPriceSignal } from '../services/template-api-service.js';

class MpnPriceSignal extends LitElement {
  static properties = {
    _itemType: { state: true },
    _price: { state: true },
    _status: { state: true },
  };

  static styles = css`
    :host {
      display: block;
      background: #f8f9fa;
      border-bottom: 1px solid var(--mpn-border-color);
      padding: var(--mpn-spacing-sm) var(--mpn-spacing-lg);
    }

    .bar {
      display: flex;
      align-items: center;
      gap: var(--mpn-spacing-md);
      flex-wrap: wrap;
    }

    .bar__label {
      font-size: 13px;
      font-weight: 600;
      color: #5f6368;
      text-transform: uppercase;
      letter-spacing: 0.04em;
      white-space: nowrap;
    }

    select,
    input[type='number'] {
      height: 32px;
      padding: 0 8px;
      border: 1px solid var(--mpn-border-color);
      border-radius: var(--mpn-radius);
      font-size: 14px;
      background: #fff;
    }

    select { min-width: 120px; }
    input[type='number'] { width: 140px; }

    .btn-send {
      height: 32px;
      padding: 0 16px;
      border: none;
      border-radius: var(--mpn-radius);
      background: var(--mpn-color-primary);
      color: #fff;
      font-size: 14px;
      cursor: pointer;
      white-space: nowrap;
    }

    .btn-send:hover { opacity: 0.9; }
    .btn-send:disabled { opacity: 0.5; cursor: default; }

    .status {
      font-size: 13px;
      padding: 2px 8px;
      border-radius: var(--mpn-radius);
    }

    .status--ok { color: #1e8e3e; background: #e6f4ea; }
    .status--err { color: var(--mpn-color-danger); background: #fce8e6; }
  `;

  constructor() {
    super();
    this._itemType = 'gold';
    this._price = '';
    this._status = null;
  }

  async _onSend() {
    if (!this._price) return;
    this._status = null;
    try {
      await sendPriceSignal(this._itemType, this._price);
      this._status = { ok: true, msg: 'Sygnał wysłany' };
    } catch (e) {
      this._status = { ok: false, msg: `Błąd: ${e.message}` };
    }
  }

  render() {
    return html`
      <div class="bar">
        <span class="bar__label">Sygnał cenowy</span>

        <select .value=${this._itemType} @change=${e => { this._itemType = e.target.value; this._status = null; }}>
          <option value="gold">Gold</option>
          <option value="silver">Silver</option>
          <option value="platinum">Platinum</option>
        </select>

        <input
          type="number"
          step="0.01"
          min="0"
          placeholder="Cena"
          .value=${this._price}
          @input=${e => { this._price = e.target.value; this._status = null; }}
        />

        <button
          class="btn-send"
          ?disabled=${!this._price}
          @click=${this._onSend}
        >Wyślij</button>

        ${this._status ? html`
          <span class="status ${this._status.ok ? 'status--ok' : 'status--err'}">
            ${this._status.msg}
          </span>
        ` : ''}
      </div>
    `;
  }
}

customElements.define('mpn-price-signal', MpnPriceSignal);
