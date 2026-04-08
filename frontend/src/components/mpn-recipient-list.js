import { LitElement, html, css } from 'lit';
import './mpn-recipient-row.js';

class MpnRecipientList extends LitElement {
  static properties = {
    recipients: { type: Array },
  };

  static styles = css`
    :host {
      display: block;
    }

    .add-btn {
      margin-top: var(--mpn-spacing-sm);
      padding: 5px 12px;
      background: transparent;
      color: var(--mpn-color-primary);
      border: 1px solid var(--mpn-color-primary);
      border-radius: var(--mpn-radius);
      cursor: pointer;
      font-size: 13px;
    }

    .add-btn:hover {
      background: var(--mpn-selected-bg);
    }

    .empty {
      font-size: 13px;
      color: #80868b;
      margin-bottom: var(--mpn-spacing-sm);
    }
  `;

  constructor() {
    super();
    this.recipients = [];
  }

  _emit(recipients) {
    this.dispatchEvent(new CustomEvent('mpn-recipients-changed', {
      detail: { recipients },
      bubbles: true,
      composed: true,
    }));
  }

  _onAdd() {
    this._emit([...this.recipients, { id: crypto.randomUUID(), email: '' }]);
  }

  _onChanged(index, recipient) {
    this._emit(this.recipients.map((r, i) => i === index ? recipient : r));
  }

  _onRemoved(index) {
    this._emit(this.recipients.filter((_, i) => i !== index));
  }

  render() {
    return html`
      ${this.recipients.length === 0
        ? html`<p class="empty">Brak odbiorców.</p>`
        : this.recipients.map((r, i) => html`
            <mpn-recipient-row
              .recipient=${r}
              @mpn-recipient-changed=${e => this._onChanged(i, e.detail.recipient)}
              @mpn-recipient-removed=${() => this._onRemoved(i)}
            ></mpn-recipient-row>
          `)
      }
      <button type="button" class="add-btn" @click=${this._onAdd}>Dodaj</button>
    `;
  }
}

customElements.define('mpn-recipient-list', MpnRecipientList);
