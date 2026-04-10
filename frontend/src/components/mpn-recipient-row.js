import { LitElement, html, css } from 'lit';
import { IsEmail } from '@lion/ui/form-core.js';
import '@lion/ui/define/lion-input.js';

class MpnRecipientRow extends LitElement {
  static properties = {
    recipient: { type: Object },
  };

  static styles = css`
    :host {
      display: block;
      margin-bottom: var(--mpn-spacing-sm);
    }

    .row {
      display: flex;
      align-items: center;
      gap: var(--mpn-spacing-sm);
    }

    .row lion-input {
      flex: 1;
    }

    .remove-btn {
      padding: 5px 10px;
      background: transparent;
      color: var(--mpn-color-danger);
      border: 1px solid var(--mpn-color-danger);
      border-radius: var(--mpn-radius);
      cursor: pointer;
      font-size: 13px;
      white-space: nowrap;
    }

    .remove-btn:hover {
      background: #fce8e6;
    }
  `;

  _validators = [new IsEmail()];

  constructor() {
    super();
    this.recipient = null;
  }

  _onChange(e) {
    const emailValid = !e.target.hasFeedbackFor?.includes('error') && !!e.target.modelValue?.trim();
    this.dispatchEvent(new CustomEvent('mpn-recipient-changed', {
      detail: { recipient: { ...this.recipient, email: e.target.modelValue, _emailValid: emailValid } },
      bubbles: false,
    }));
  }

  _onRemove() {
    this.dispatchEvent(new CustomEvent('mpn-recipient-removed', {
      bubbles: false,
    }));
  }

  render() {
    return html`
      <div class="row">
        <lion-input
          type="email"
          label="E-mail"
          .modelValue=${this.recipient?.email ?? ''}
          .validators=${this._validators}
          @model-value-changed=${this._onChange}
        ></lion-input>
        <button type="button" class="remove-btn" @click=${this._onRemove}>Usuń</button>
      </div>
    `;
  }
}

customElements.define('mpn-recipient-row', MpnRecipientRow);
