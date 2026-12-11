import { injectGlobalWebcomponentCss } from 'Frontend/generated/jar-resources/theme-util.js';

import '@vaadin/app-layout/src/vaadin-app-layout.js';
import '@vaadin/icons/vaadin-iconset.js';
import '@vaadin/icon/src/vaadin-icon.js';
import '@vaadin/tooltip/src/vaadin-tooltip.js';
import '@vaadin/avatar/src/vaadin-avatar.js';
import '@vaadin/button/src/vaadin-button.js';
import 'Frontend/generated/jar-resources/disableOnClickFunctions.js';
import '@vaadin/horizontal-layout/src/vaadin-horizontal-layout.js';
import '@vaadin/dialog/src/vaadin-dialog.js';
import '@vaadin/app-layout/src/vaadin-drawer-toggle.js';
import '@vaadin/side-nav/src/vaadin-side-nav.js';
import '@vaadin/side-nav/src/vaadin-side-nav-item.js';
import '@vaadin/grid/src/vaadin-grid.js';
import '@vaadin/grid/src/vaadin-grid-column.js';
import '@vaadin/grid/src/vaadin-grid-sorter.js';
import '@vaadin/checkbox/src/vaadin-checkbox.js';
import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import 'Frontend/generated/jar-resources/flow-component-directive.js';
import 'Frontend/generated/jar-resources/vaadin-grid/gridConnector.ts';
import 'Frontend/generated/jar-resources/vaadin-grid/vaadin-grid-flow-selection-column.ts';
import '@vaadin/grid/src/vaadin-grid-column-group.js';
import 'Frontend/generated/jar-resources/lit-renderer.ts';
import '@vaadin/context-menu/src/vaadin-context-menu.js';
import 'Frontend/generated/jar-resources/vaadin-context-menu/contextMenuConnector.ts';
import 'Frontend/generated/jar-resources/vaadin-context-menu/contextMenuTargetConnector.ts';
import '@vaadin/text-field/src/vaadin-text-field.js';
import '@vaadin/combo-box/src/vaadin-combo-box.js';
import 'Frontend/generated/jar-resources/vaadin-combo-box/comboBoxConnector.ts';
import '@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box.js';
import '@vaadin/notification/src/vaadin-notification.js';
import '@vaadin/integer-field/src/vaadin-integer-field.js';
import '@vaadin/date-picker/src/vaadin-date-picker.js';
import 'Frontend/generated/jar-resources/vaadin-date-picker/datepickerConnector.ts';
import '@vaadin/vertical-layout/src/vaadin-vertical-layout.js';
import '@vaadin/upload/src/vaadin-upload.js';
import 'Frontend/generated/jar-resources/vaadin-upload/uploadManagerConnector.ts';
import '@vaadin/confirm-dialog/src/vaadin-confirm-dialog.js';
import '@vaadin/password-field/src/vaadin-password-field.js';
import '@vaadin/common-frontend/ConnectionIndicator.js';
import 'Frontend/generated/jar-resources/ReactRouterOutletElement.tsx';

const loadOnDemand = (key) => {
  const pending = [];
  if (key === '08411825046cd1bdbd3d2f81bf924c0edb140c0b2459e89ff45842c3afce23d2') {
    pending.push(import('./chunks/chunk-a7486743e62fd22c2e0a3e6cd03e1d75c5d15229d0812c968a2b5a12d89da2ba.js'));
  }
  if (key === '1dce6f98bf9d0f932886b8475c3f601fafc5d079ecefd08ffed9fc88d07a85a5') {
    pending.push(import('./chunks/chunk-42bb3f184244456b29513dc390f84d972197266af449bb8ffcc0ca41459f06a4.js'));
  }
  if (key === '81117b6c3a82e8c0cb4976a7e25a76b307b38f3a1b0f93d0f8ae18c1dbf99c71') {
    pending.push(import('./chunks/chunk-e5e31465d72da0061b01ddf1af59f2a9d389076a3c87c99572bfbc0e7b6fb376.js'));
  }
  if (key === '2886b69cf95863a04e69c8b52a4f68ee0960b5c81c570cb872d60c52de499964') {
    pending.push(import('./chunks/chunk-42bb3f184244456b29513dc390f84d972197266af449bb8ffcc0ca41459f06a4.js'));
  }
  if (key === 'e073f6fae81e9e176f4f6ba07dd8fe19ab9af83f13e3f80e22707e74340a1475') {
    pending.push(import('./chunks/chunk-1a45878b8524d85032d8352cc1dde76e6d55927544d8a87ecffa21208107f81c.js'));
  }
  if (key === '2fe8ae92ffeef459f7e5b66461799cb1786f40b2d7110c1d56e607ad8eda617a') {
    pending.push(import('./chunks/chunk-41385f9ff495cae1eb2fa6f18d9252dfd9d172b35e6c73458f064410d23fcd65.js'));
  }
  return Promise.all(pending);
}
window.Vaadin = window.Vaadin || {};
window.Vaadin.Flow = window.Vaadin.Flow || {};
window.Vaadin.Flow.loadOnDemand = loadOnDemand;
window.Vaadin.Flow.resetFocus = () => {
 let ae=document.activeElement;
 while(ae&&ae.shadowRoot) ae = ae.shadowRoot.activeElement;
 return !ae || ae.blur() || ae.focus() || true;
}