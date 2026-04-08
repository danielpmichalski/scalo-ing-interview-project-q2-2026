import { LitElement, html, css } from 'lit';

class MpnTemplateListItem extends LitElement {
  static properties = {
    template: { type: Object },
    selected: { type: Boolean, reflect: true },
  };

  static styles = css`
    :host {
      display: block;
    }

    .item {
      padding: 0.75rem var(--mpn-spacing-md);
      cursor: pointer;
      border-bottom: 1px solid var(--mpn-border-color);
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      transition: background 0.1s;
    }

    .item:hover {
      background: var(--mpn-hover-bg);
    }

    :host([selected]) .item {
      background: var(--mpn-selected-bg);
      font-weight: 600;
      color: var(--mpn-color-primary);
    }
  `;

  constructor() {
    super();
    this.template = null;
    this.selected = false;
  }

  _onSelect() {
    this.dispatchEvent(new CustomEvent('mpn-template-select', {
      detail: { templateId: this.template.id },
      bubbles: true,
      composed: true,
    }));
  }

  render() {
    return html`
      <li class="item" @click=${this._onSelect}>
        ${this.template?.name ?? '—'}
      </li>
    `;
  }
}

customElements.define('mpn-template-list-item', MpnTemplateListItem);
