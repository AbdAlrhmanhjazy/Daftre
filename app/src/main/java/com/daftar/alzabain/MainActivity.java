<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <title>تطبيق دفتري - إدارة الديون والحسابات</title>

  <meta name="apple-mobile-web-app-capable" content="yes" />
  <meta name="apple-mobile-web-app-status-bar-style" content="black-translucent" />
  <meta name="apple-mobile-web-app-title" content="دفتري" />
  <meta name="theme-color" content="#0B876B" />
  <link rel="manifest" href="manifest.json" />

  <script src="https://www.gstatic.com/firebasejs/10.12.2/firebase-app-compat.js"></script>
  <script src="https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore-compat.js"></script>

  <style>
    :root {
      --bg-main: #0F1614;
      --bg-card: #18221F;
      --bg-input: #202D29;
      --text-main: #F1F5F9;
      --text-muted: #96ACA4;
      --primary: #0B876B;
      --primary-light: #14B896;
      --debt-color: #E11D48;
      --pay-color: #10B981;
      --supplier-color: #2563EB;
      --border-color: #263530;
    }

    body.light-mode {
      --bg-main: #F3F6F5;
      --bg-card: #FFFFFF;
      --bg-input: #EEF2F1;
      --text-main: #0F172A;
      --text-muted: #64748B;
      --border-color: #E2E8F0;
    }

    * { box-sizing: border-box; margin: 0; padding: 0; font-family: Tahoma, Arial, system-ui, sans-serif; -webkit-tap-highlight-color: transparent; }
    body { background: var(--bg-main); color: var(--text-main); padding-bottom: 88px; transition: background 0.25s ease, color 0.25s ease; }
    .hidden { display: none !important; }

    .toast-msg { position: fixed; bottom: 82px; left: 50%; transform: translateX(-50%) translateY(20px); background: #14B896; color: #091E18; padding: 10px 20px; border-radius: 24px; font-weight: bold; font-size: 13px; box-shadow: 0 8px 20px rgba(0,0,0,0.35); z-index: 350; opacity: 0; pointer-events: none; transition: all 0.25s ease; white-space: nowrap; }
    .toast-msg.show { opacity: 1; transform: translateX(-50%) translateY(0); }

    .fullscreen-overlay { position: fixed; inset: 0; background: radial-gradient(circle at top, #152923, #0F1614 70%); color: #fff; z-index: 200; display: flex; flex-direction: column; justify-content: center; align-items: center; padding: 20px; overflow-y: auto; }
    .auth-card { background: #18221F; border: 1px solid #2A3D37; border-radius: 24px; padding: 26px 22px; width: 100%; max-width: 390px; text-align: center; box-shadow: 0 18px 45px rgba(0,0,0,0.55); animation: popIn 0.28s ease; }
    @keyframes popIn { from { transform: scale(0.95); opacity: 0; } to { transform: scale(1); opacity: 1; } }
    .logo-pill { display: inline-block; background: linear-gradient(135deg, #0B876B, #14B896); color: #fff; padding: 9px 26px; border-radius: 16px; font-size: 23px; font-weight: bold; margin-bottom: 12px; box-shadow: 0 6px 16px rgba(20,184,150,0.3); }
    .dev-id-box { background: #111A17; border: 1px dashed #14B896; border-radius: 16px; padding: 14px; margin: 16px 0; }
    .dev-id-num { font-size: 30px; font-weight: bold; color: #2DD4A8; letter-spacing: 5px; margin: 6px 0; }
    .copy-mini-btn { background: #202D29; color: #A7F3D0; border: 1px solid #2D403A; padding: 8px 16px; border-radius: 10px; font-size: 13px; cursor: pointer; }

    .top-bar { display: flex; justify-content: space-between; align-items: center; padding: 14px 16px; background: var(--bg-card); border-bottom: 1px solid var(--border-color); position: sticky; top: 0; z-index: 20; }
    .top-actions { display: flex; gap: 8px; }
    .icon-btn { background: var(--bg-input); border: 1px solid var(--border-color); color: var(--text-main); padding: 8px 11px; border-radius: 11px; cursor: pointer; font-size: 15px; transition: transform 0.12s; text-decoration: none; display: inline-flex; align-items: center; justify-content: center; }
    .icon-btn:active { transform: scale(0.93); }
    .shop-info { text-align: left; }
    .date-label { font-size: 11px; color: var(--text-muted); display: block; }
    .shop-info h1 { font-size: 18px; color: var(--primary-light); font-weight: 800; }

    #app-content { padding: 14px; max-width: 600px; margin: auto; }
    .tab-view { animation: fadeSlide 0.2s ease; }
    @keyframes fadeSlide { from { opacity: 0; transform: translateY(6px); } to { opacity: 1; transform: translateY(0); } }

    .hero-card { background: linear-gradient(135deg, #085E4A, #12A889); color: #fff; border-radius: 20px; padding: 18px; margin-bottom: 14px; box-shadow: 0 10px 24px rgba(11,135,107,0.28); position: relative; overflow: hidden; }
    .hero-top { display: flex; justify-content: space-between; align-items: flex-start; gap: 8px; }
    .hero-label { font-size: 12px; opacity: 0.92; }
    .hero-amount { font-size: 32px; font-weight: 800; margin: 4px 0; }
    .hero-sub { font-size: 12px; opacity: 0.9; }
    .hero-badges-col { display: flex; flex-direction: column; gap: 6px; align-items: flex-end; }
    .pill-badge { background: rgba(0,0,0,0.22); padding: 5px 11px; border-radius: 20px; font-size: 11px; white-space: nowrap; }
    .hero-stats-row { display: flex; gap: 6px; margin-top: 14px; padding-top: 12px; border-top: 1px solid rgba(255,255,255,0.18); font-size: 11px; flex-wrap: wrap; }
    .mini-stat { background: rgba(255,255,255,0.15); padding: 5px 10px; border-radius: 12px; }
    .mini-stat.warn { background: #DC2626; cursor: pointer; font-weight: bold; }

    .alert-banner { background: linear-gradient(135deg, #1D4ED8, #2563EB); color: #fff; padding: 11px; border-radius: 14px; margin-bottom: 14px; font-size: 13px; text-align: center; cursor: pointer; font-weight: bold; }

    .section-card { background: var(--bg-card); border: 1px solid var(--border-color); border-radius: 18px; padding: 14px; margin-bottom: 14px; }
    .section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; gap: 6px; flex-wrap: wrap; }
    .section-header h3 { font-size: 15px; font-weight: 800; }
    .text-btn { background: none; border: none; color: var(--primary-light); font-weight: bold; cursor: pointer; font-size: 13px; }

    .quick-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; }
    .quick-item { background: var(--bg-input); border: 1px solid var(--border-color); border-radius: 14px; padding: 10px 4px; text-align: center; cursor: pointer; }
    .avatar-circle { width: 38px; height: 38px; border-radius: 50%; background: linear-gradient(135deg, var(--primary), var(--primary-light)); color: #fff; display: flex; align-items: center; justify-content: center; margin: 0 auto 6px; font-weight: bold; font-size: 15px; }
    .quick-item span { font-size: 11px; display: block; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; font-weight: 600; }

    .list-stack { display: flex; flex-direction: column; gap: 8px; }
    .person-row { background: var(--bg-card); border: 1px solid var(--border-color); padding: 12px 14px; border-radius: 15px; display: flex; justify-content: space-between; align-items: center; cursor: pointer; }
    .person-row-right { display: flex; align-items: center; gap: 11px; }
    .person-meta h4 { font-size: 15px; margin-bottom: 3px; }
    .person-meta span { font-size: 11px; color: var(--text-muted); }
    .person-bal { text-align: left; font-weight: 800; font-size: 16px; }
    .bal-debt { color: var(--debt-color); }
    .bal-supp { color: #3B82F6; }
    .bal-zero { color: var(--pay-color); }

    .segmented-control { display: flex; background: var(--bg-card); padding: 4px; border-radius: 14px; margin-bottom: 12px; border: 1px solid var(--border-color); }
    .seg-btn { flex: 1; padding: 10px; border: none; background: transparent; color: var(--text-muted); border-radius: 10px; font-weight: bold; cursor: pointer; font-size: 14px; }
    .seg-btn.active { background: var(--primary); color: #fff; }
    .search-box { display: flex; align-items: center; background: var(--bg-card); border: 1px solid var(--border-color); border-radius: 14px; padding: 6px 12px; margin-bottom: 10px; gap: 8px; }
    .search-box input { background: none; border: none; color: var(--text-main); width: 100%; outline: none; font-size: 14px; margin: 0; padding: 4px; }
    .mic-btn { background: var(--bg-input); border: 1px solid var(--border-color); color: var(--primary-light); width: 36px; height: 36px; border-radius: 50%; display: flex; align-items: center; justify-content: center; cursor: pointer; font-size: 16px; flex-shrink: 0; }
    .mic-btn.listening { background: #DC2626; color: #fff; animation: pulseMic 1s infinite; }
    @keyframes pulseMic { 0% { transform: scale(1); } 50% { transform: scale(1.12); } 100% { transform: scale(1); } }

    .filter-chips { display: flex; gap: 6px; overflow-x: auto; margin-bottom: 10px; scrollbar-width: none; }
    .filter-chips::-webkit-scrollbar { display: none; }
    .chip { background: var(--bg-card); border: 1px solid var(--border-color); color: var(--text-muted); padding: 7px 14px; border-radius: 20px; font-size: 12px; cursor: pointer; white-space: nowrap; font-weight: 600; }
    .chip.active { background: var(--primary); color: #fff; border-color: var(--primary); }

    .dual-choice-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin: 14px 0 8px; }
    .choice-tile { border-radius: 16px; padding: 18px 10px; text-align: center; cursor: pointer; border: 2px solid transparent; transition: transform 0.15s; }
    .choice-tile:active { transform: scale(0.95); }
    .choice-cust { background: rgba(225, 29, 72, 0.14); border-color: #E11D48; color: var(--text-main); }
    .choice-supp { background: rgba(37, 99, 235, 0.14); border-color: #2563EB; color: var(--text-main); }
    .choice-tile .tile-icon { font-size: 30px; display: block; margin-bottom: 6px; }
    .choice-tile strong { display: block; font-size: 15px; margin-bottom: 3px; }
    .choice-tile span { font-size: 11px; color: var(--text-muted); }

    .phone-calc-wrap { background: #111816; border: 1px solid #2A3D37; border-radius: 18px; padding: 10px; margin: 8px 0 10px; direction: ltr; }
    .calc-screen { background: #0B100E; border-radius: 12px; padding: 10px 12px; text-align: right; margin-bottom: 8px; min-height: 54px; display: flex; flex-direction: column; justify-content: center; }
    .calc-expr { font-size: 12px; color: #94A3B8; min-height: 16px; overflow-x: auto; }
    .calc-res { font-size: 22px; font-weight: bold; color: #2DD4A8; }
    .calc-keys { display: grid; grid-template-columns: repeat(4, 1fr); gap: 6px; }
    .c-key { background: #1F2C28; color: #F1F5F9; border: none; border-radius: 12px; height: 42px; font-size: 17px; font-weight: bold; cursor: pointer; transition: 0.1s; }
    .c-key:active { transform: scale(0.93); background: #2D3F3A; }
    .c-key.op { background: #16382E; color: #2DD4A8; font-size: 19px; }
    .c-key.clr { background: rgba(225, 29, 72, 0.22); color: #FB7185; }
    .c-key.eq { background: linear-gradient(135deg, #0B876B, #14B896); color: #fff; }

    .detail-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
    .detail-card { border-radius: 18px; padding: 18px; color: #fff; margin-bottom: 12px; text-align: center; }
    .customer-theme { background: linear-gradient(135deg, #BE123C, #E11D48); }
    .supplier-theme { background: linear-gradient(135deg, #1D4ED8, #2563EB); }
    .detail-amount { font-size: 34px; font-weight: 800; margin: 6px 0; }
    .detail-pills { display: flex; justify-content: center; gap: 6px; font-size: 11px; flex-wrap: wrap; }
    .detail-pills span { background: rgba(0,0,0,0.22); padding: 4px 9px; border-radius: 10px; }

    .tx-buttons-row, .share-actions-row { display: flex; gap: 7px; margin-bottom: 10px; }
    .tx-buttons-row button, .share-actions-row button { flex: 1; padding: 12px 4px; border-radius: 13px; border: none; font-weight: bold; cursor: pointer; font-size: 12px; }
    .btn-debt { background: var(--debt-color); color: #fff; }
    .btn-pay { background: var(--pay-color); color: #fff; }
    .btn-return { background: #F59E0B; color: #fff; }
    .btn-whatsapp { background: #16A34A; color: #fff; }
    .btn-outline { background: var(--bg-card); color: var(--text-main); border: 1px solid var(--border-color) !important; }
    .reminder-bar { background: var(--bg-card); border: 1px dashed var(--border-color); padding: 10px; border-radius: 13px; text-align: center; font-size: 12px; margin-bottom: 10px; cursor: pointer; }

    .note-chips { display: flex; gap: 6px; flex-wrap: wrap; margin: -2px 0 10px; }
    .note-chip { background: var(--bg-input); border: 1px solid var(--border-color); color: var(--primary-light); padding: 5px 10px; border-radius: 10px; font-size: 12px; cursor: pointer; }

    .bottom-nav { position: fixed; bottom: 0; left: 0; right: 0; background: var(--bg-card); border-top: 1px solid var(--border-color); display: flex; justify-content: space-around; align-items: center; height: 68px; z-index: 30; }
    .nav-item { background: none; border: none; color: var(--text-muted); display: flex; flex-direction: column; align-items: center; font-size: 11px; gap: 3px; cursor: pointer; }
    .nav-item.active { color: var(--primary-light); font-weight: bold; }
    .nav-icon { font-size: 18px; }
    .fab-add { width: 54px; height: 54px; border-radius: 50%; background: linear-gradient(135deg, #0B876B, #14B896); color: #fff; border: none; font-size: 28px; font-weight: bold; margin-top: -24px; box-shadow: 0 6px 16px rgba(20, 184, 150, 0.45); cursor: pointer; }

    .modal-backdrop { position: fixed; inset: 0; background: rgba(0,0,0,0.75); backdrop-filter: blur(2px); z-index: 90; display: flex; align-items: center; justify-content: center; padding: 14px; }
    .modal-box { background: var(--bg-card); border: 1px solid var(--border-color); border-radius: 20px; padding: 16px; width: 100%; max-width: 440px; animation: popIn 0.2s ease; max-height: 92vh; overflow-y: auto; }
    input, select { width: 100%; padding: 11px; margin: 6px 0 10px; border-radius: 12px; border: 1px solid var(--border-color); background: var(--bg-input); color: var(--text-main); font-size: 14px; outline: none; }
    .currency-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px; margin: 10px 0 16px; }
    .curr-btn { padding: 11px; border-radius: 12px; border: 1px solid #263530; background: #202D29; color: #fff; cursor: pointer; font-size: 14px; }
    .curr-btn.active { border-color: #14B896; background: rgba(20,184,150,0.22); font-weight: bold; }
    .btn-primary { background: linear-gradient(135deg, #0B876B, #14B896); color: #fff; border: none; padding: 12px; border-radius: 12px; font-weight: bold; cursor: pointer; font-size: 14px; }
    .btn-cancel { background: var(--bg-input); color: var(--text-main); border: none; padding: 12px; border-radius: 12px; cursor: pointer; font-size: 14px; }
    .btn-danger { background: #DC2626; color: #fff; border: none; padding: 12px; border-radius: 12px; cursor: pointer; font-weight: bold; font-size: 14px; }
    .btn-warn { background: #D97706; color: #fff; border: none; padding: 9px 11px; border-radius: 11px; cursor: pointer; font-weight: bold; font-size: 12px; }
    .full-w { width: 100%; }
    .modal-btns { display: flex; gap: 8px; margin-top: 8px; }
    .modal-btns button { flex: 1; }
    .action-row-btn { display: flex; justify-content: space-between; align-items: center; width: 100%; text-align: right; background: var(--bg-input); border: 1px solid var(--border-color); color: var(--text-main); padding: 13px; border-radius: 13px; margin-bottom: 8px; cursor: pointer; font-size: 14px; }
    .report-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; margin-bottom: 14px; }
    .rep-box { padding: 14px; border-radius: 15px; color: #fff; }
    .rep-box.green { background: linear-gradient(135deg, #096B54, #0B876B); }
    .rep-box.blue { background: linear-gradient(135deg, #1D4ED8, #2563EB); }
    .rep-box.dark { background: var(--bg-card); border: 1px solid var(--border-color); color: var(--text-main); }
    .rep-box span { font-size: 11px; display: block; opacity: 0.88; }
    .rep-box strong { font-size: 19px; }

    .date-range-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; background: var(--bg-input); padding: 10px; border-radius: 14px; border: 1px solid var(--border-color); margin-bottom: 10px; }
    .date-range-grid label { font-size: 11px; color: var(--text-muted); display: block; margin-bottom: 3px; }
    .date-range-grid input[type="date"] { margin: 0; padding: 8px; font-size: 12px; background: var(--bg-card); }

    .late-item-card { background: var(--bg-input); border: 1px solid var(--border-color); border-radius: 13px; padding: 11px; margin-bottom: 8px; }
    .late-item-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
    .late-item-btns { display: flex; gap: 6px; }
    .late-item-btns button { flex: 1; padding: 8px; border-radius: 9px; border: none; font-weight: bold; font-size: 12px; cursor: pointer; }

    .statement-paper { background: #fff; color: #000; padding: 16px; border-radius: 10px; margin: 8px 0; max-height: 44vh; overflow-y: auto; font-size: 12.5px; }
    .hide-nums .sensitive { filter: blur(6px); }
    .hint-text { font-size: 11px; color: var(--text-muted); }

    @media print {
      body * { visibility: hidden; }
      #printable-statement, #printable-statement * { visibility: visible; }
      #printable-statement { position: fixed; inset: 0; max-height: none; overflow: visible; padding: 20px; }
    }
  </style>
</head>
<body class="dark-mode">

  <div id="toast" class="toast-msg"></div>

  <div id="admin-broadcast-modal" class="modal-backdrop hidden" style="z-index: 280;">
    <div class="modal-box" style="text-align:center; border-color:#14B896;">
      <div style="font-size:40px; margin-bottom:8px;">📢</div>
      <h3 id="broadcast-title" style="color:#14B896; margin-bottom:8px;">رسالة من الإدارة</h3>
      <p id="broadcast-body" style="font-size:13.5px; line-height:1.7; margin-bottom:16px; color:var(--text-main);"></p>
      <button type="button" class="btn-primary full-w" onclick="dismissAdminBroadcast()">✓ تم الاطلاع</button>
    </div>
  </div>

  <div id="maintenance-screen" class="fullscreen-overlay hidden" style="z-index: 260;">
    <div class="auth-card">
      <div style="font-size:48px; margin-bottom:10px;">🛠️</div>
      <h2 style="color:#FBBF24; margin-bottom:8px;">التطبيق في وضع الصيانة</h2>
      <p id="maintenance-msg-text" style="color:#96ACA4; font-size:13.5px; line-height:1.7;">جاري ترقية الخوادم وتحسين الأداء، سنعود للعمل خلال دقائق قليلة.</p>
    </div>
  </div>

  <div id="force-update-screen" class="fullscreen-overlay hidden" style="z-index: 255;">
    <div class="auth-card">
      <div style="font-size:48px; margin-bottom:10px;">🚀</div>
      <h2 style="color:#2DD4A8; margin-bottom:8px;">يتوفر تحديث جديد مهم!</h2>
      <p style="color:#96ACA4; font-size:13px; line-height:1.6; margin-bottom:14px;">تم إصدار النسخة الجديدة <b id="new-version-badge" style="color:#fff;">v2.8</b> بمزايا وتحسينات جديدة.<br>اضغط أدناه لتحديث نسختك فوراً دون فقدان أي بيانات.</p>
      <button type="button" class="btn-primary full-w" onclick="applyForcedUpdate()">تحديث التطبيق الآن ✨</button>
    </div>
  </div>

  <div id="suspended-screen" class="fullscreen-overlay hidden" style="z-index: 250;">
    <div class="auth-card">
      <div style="font-size:48px; margin-bottom:10px;">⛔</div>
      <h2 id="susp-title" style="color:#F87171; margin-bottom:8px;">تم إيقاف ترخيص هذه النسخة</h2>
      <p id="susp-desc" style="color:#96ACA4; font-size:13px; line-height:1.6;">تم تعطيل الوصول إلى التطبيق على هذا الجهاز من قِبل الإدارة.<br>يرجى التواصل مع الدعم الفني لإعادة التفعيل.</p>
      <div class="dev-id-box">
        <div style="font-size:12px;color:#96ACA4;">رقم الجهاز:</div>
        <div class="dev-id-num" id="susp-device-num">------</div>
      </div>
    </div>
  </div>

  <div id="activation-screen" class="fullscreen-overlay hidden">
    <div class="auth-card">
      <div class="logo-pill">دفتري</div>
      <h2 style="margin-bottom:6px;">🔐 تفعيل التطبيق</h2>
      <p style="color:#96ACA4;font-size:13px;">أرسل رقم جهازك للإدارة للحصول على كود التفعيل</p>
      <div class="dev-id-box">
        <div style="font-size:12px;color:#96ACA4;">رقم جهازك الخاص:</div>
        <div class="dev-id-num" id="act-device-num">------</div>
        <button type="button" class="copy-mini-btn" onclick="copyMyDeviceNum()">📋 نسخ رقم الجهاز</button>
      </div>
      <input type="number" id="act-code-input" placeholder="أدخل كود التفعيل (6 أرقام)" style="text-align:center;font-size:20px;letter-spacing:4px;background:#0F1614;color:#fff;border-color:#263530;" />
      <button type="button" class="btn-primary full-w" onclick="verifyActivationCode()">تفعيل التطبيق الآن</button>
    </div>
  </div>

  <div id="pin-lock-screen" class="fullscreen-overlay hidden">
    <div class="auth-card">
      <div class="logo-pill">دفتري</div>
      <h2 style="margin-bottom:6px;">🔒 التطبيق مقفل</h2>
      <p style="color:#96ACA4;font-size:13px;margin-bottom:14px;">أدخل كلمة سر التطبيق للمتابعة</p>
      <input type="password" inputmode="numeric" maxlength="6" id="pin-unlock-input" placeholder="••••" style="text-align:center;font-size:24px;letter-spacing:8px;background:#0F1614;color:#fff;border-color:#263530;" />
      <button type="button" class="btn-primary full-w" onclick="unlockAppWithPin()">فتح الدفتر</button>
    </div>
  </div>

  <div id="onboarding-screen" class="fullscreen-overlay hidden">
    <div class="auth-card">
      <div class="logo-pill">دفتري</div>
      <h2 style="margin-bottom:6px;">جهّز دفترك في دقيقة</h2>
      <p style="color:#96ACA4;font-size:12px;margin-bottom:16px;">يعمل بدون إنترنت • محفوظ على جهازك • كشوف مصوّرة و PDF</p>
      <div style="text-align:right;">
        <label style="font-size:13px;color:#96ACA4;">اسم المحل أو النشاط التجاري</label>
        <input type="text" id="setup-shop-name" placeholder="مثال: خضروات وفواكه / بقالة النور" style="background:#0F1614;color:#fff;border-color:#263530;" />
        <label style="font-size:13px;color:#96ACA4;">اختر عملة حساباتك</label>
        <div class="currency-grid">
          <button type="button" class="curr-btn active" data-curr="₪">₪ شيكل</button>
          <button type="button" class="curr-btn" data-curr="$">$ دولار</button>
          <button type="button" class="curr-btn" data-curr="د.أ">د.أ دينار</button>
          <button type="button" class="curr-btn" data-curr="ج.م">ج.م جنيه</button>
        </div>
      </div>
      <button type="button" class="btn-primary full-w" onclick="completeOnboarding()">ابدأ العمل الآن</button>
    </div>
  </div>

  <header class="top-bar">
    <div class="top-actions">
      <button class="icon-btn" onclick="toggleTheme()" title="الوضع الليلي/النهاري" id="theme-icon">☀️</button>
      <button class="icon-btn" onclick="hideAmountsToggle()" title="إخفاء/إظهار الأرقام">👁️</button>
      <button class="icon-btn" onclick="switchTab('settings')" title="الإعدادات">⚙️</button>
    </div>
    <div class="shop-info">
      <span class="date-label" id="today-date"></span>
      <h1 id="display-shop-name">دفتري</h1>
    </div>
  </header>

  <main id="app-content">
    <section id="tab-home" class="tab-view active">
      <div class="hero-card">
        <div class="hero-top">
          <div>
            <span class="hero-label">إجمالي المتبقي لك (الزبائن)</span>
            <div class="hero-amount"><span class="curr-sym">₪</span> <span id="total-customers-debt" class="sensitive">0</span></div>
            <span class="hero-sub" id="customers-count-badge">0 زبوناً عليهم ديون</span>
          </div>
          <div class="hero-badges-col">
            <span class="pill-badge">علي للتجار: <b id="total-suppliers-debt" class="sensitive">0</b> <span class="curr-sym">₪</span></span>
            <span class="pill-badge">الصافي: <b id="net-balance" class="sensitive">0</b> <span class="curr-sym">₪</span></span>
          </div>
        </div>
        <div class="hero-stats-row">
          <div class="mini-stat">ديون اليوم: <b id="today-debts" class="sensitive">0</b> <span class="curr-sym">₪</span></div>
          <div class="mini-stat">دفعات اليوم: <b id="today-payments" class="sensitive">0</b> <span class="curr-sym">₪</span></div>
          <div class="mini-stat warn" onclick="goToLateFilter()">متأخرون: <b id="late-count">0</b></div>
        </div>
      </div>

      <div id="suppliers-alert-banner" class="alert-banner hidden" onclick="switchTab('people', 'supplier')">
        🔔 <span id="suppliers-alert-text">يوجد تجار عليك سدادهم قريباً</span>
      </div>

      <div class="section-card">
        <div class="section-header">
          <h3>تسجيل سريع</h3>
          <button class="text-btn" onclick="openQuickChoiceModal()">+ إضافة طرف</button>
        </div>
        <div id="quick-people-grid" class="quick-grid"></div>
      </div>

      <div class="section-card">
        <div class="section-header">
          <h3>أكبر الديون النشطة</h3>
        </div>
        <div id="top-debts-list" class="list-stack"></div>
      </div>
    </section>

    <section id="tab-people" class="tab-view hidden">
      <div class="segmented-control">
        <button class="seg-btn active" id="seg-customer" onclick="setPersonTypeFilter('customer')">الزبائن (لك)</button>
        <button class="seg-btn" id="seg-supplier" onclick="setPersonTypeFilter('supplier')">التجار (عليك)</button>
      </div>

      <div class="search-box">
        <span>🔍</span>
        <input type="text" id="search-input" placeholder="ابحث بالاسم أو رقم الهاتف..." oninput="renderPeopleList()" />
        <button type="button" class="mic-btn" id="voice-search-btn" onclick="startVoiceSearch()" title="بحث صوتي">🎤</button>
      </div>

      <div class="filter-chips">
        <button class="chip active" data-sort="recent" onclick="setSortFilter('recent', this)">الأحدث</button>
        <button class="chip" data-sort="highest" onclick="setSortFilter('highest', this)">الأكثر مبلغاً</button>
        <button class="chip" data-sort="alpha" onclick="setSortFilter('alpha', this)">أبجدي</button>
        <button class="chip" data-sort="late" onclick="setSortFilter('late', this)">متأخرون</button>
      </div>

      <div id="people-full-list" class="list-stack"></div>
    </section>

    <section id="tab-reports" class="tab-view hidden">
      <div class="section-header" style="margin-bottom:12px;">
        <h2>التقارير والملخص العام</h2>
        <div style="display:flex; gap:6px;">
          <button class="btn-warn" onclick="openBulkMessageModal()">📣 رسائل جماعية</button>
          <button class="btn-primary" style="padding:8px 12px; font-size:12px;" onclick="openGeneralReportStatement()">🖨️ كشف شامل PDF</button>
        </div>
      </div>
      <div class="report-grid">
        <div class="rep-box green">
          <span>إجمالي ديون الزبائن (لك)</span>
          <strong id="rep-cust-total">0</strong>
        </div>
        <div class="rep-box blue">
          <span>إجمالي مستحقات التجار (عليك)</span>
          <strong id="rep-supp-total">0</strong>
        </div>
        <div class="rep-box dark">
          <span>الرصيد الصافي</span>
          <strong id="rep-net">0</strong>
        </div>
        <div class="rep-box dark">
          <span>عدد الحركات المسجلة</span>
          <strong id="rep-tx-count">0</strong>
        </div>
      </div>
      <div class="section-card">
        <h3>سجل آخر الحركات</h3>
        <div id="all-transactions-list" class="list-stack" style="margin-top:8px;"></div>
      </div>
    </section>

    <section id="tab-settings" class="tab-view hidden">
      <h2 style="margin-bottom:12px;">الإعدادات والنسخ الاحتياطي</h2>
      <div class="section-card">
        <label class="hint-text">اسم المحل (يظهر في كشف الحساب)</label>
        <input type="text" id="set-shop-name" onchange="updateSettings()" />
        
        <label class="hint-text">عملة الحسابات</label>
        <select id="set-currency" onchange="updateSettings()">
          <option value="₪">شيكل (₪)</option>
          <option value="$">دولار ($)</option>
          <option value="د.أ">دينار أردني (د.أ)</option>
          <option value="ج.م">جنيه مصري (ج.م)</option>
          <option value="ر.س">ريال سعودي (ر.س)</option>
        </select>

        <label class="hint-text">شعار المحل (اختياري لكشوف الحساب)</label>
        <div style="display:flex; gap:8px; align-items:center; margin-top:6px;">
          <label class="action-row-btn" style="cursor:pointer; margin-bottom:0; flex:1; justify-content:center;">
            <span>🖼️ اختر صورة شعار المحل</span>
            <input type="file" id="logo-file-input" accept="image/*" onchange="uploadShopLogo(event)" hidden />
          </label>
          <button type="button" id="btn-remove-logo" class="btn-danger hidden" style="padding:13px;" onclick="removeShopLogo()">حذف</button>
        </div>
        <div id="logo-preview-box" class="hidden" style="text-align:center; margin-top:10px; padding:8px; background:var(--bg-input); border-radius:12px;">
          <img id="logo-preview-img" style="max-height:60px; border-radius:8px;" />
        </div>
      </div>

      <div class="section-card">
        <h3 style="margin-bottom:10px;">الأمان والمظهر وإغلاق السنة</h3>
        <button class="action-row-btn" onclick="openPinSettingsModal()">
          <span>🔒 كلمة سر التطبيق</span>
          <b id="pin-status-label" style="color:var(--primary-light);">غير مفعّلة (اضغط للتعيين)</b>
        </button>
        <button class="action-row-btn" onclick="toggleTheme()">
          <span>🌓 الإضاءة الليلية والنهارية</span>
          <b id="theme-status-label" style="color:var(--primary-light);">وضع ليلي</b>
        </button>
        <button class="action-row-btn" onclick="openCloseYearModal()">
          <span>📦 إغلاق السنة واستعراض الأرشيف</span>
          <b id="archive-count-label" style="color:#FBBF24;">مؤرشف: 0</b>
        </button>
      </div>

      <div class="section-card">
        <h3 style="margin-bottom:10px;">النسخ الاحتياطي ومزامنة أجهزة المحل</h3>
        <button type="button" class="action-row-btn" onclick="backupToGoogleDrive()">
          <span>☁️ حفظ نسخة احتياطية على Google Drive</span>
          <span style="color:var(--primary-light);font-weight:bold;">مشاركة ↗</span>
        </button>
        <button type="button" class="action-row-btn" onclick="exportBackupJSON()">
          <span>📥 حفظ نسخة احتياطية على الجهاز</span>
          <span>ملف JSON</span>
        </button>
        <button type="button" class="action-row-btn" onclick="triggerImportBackup()">
          <span>📤 استعادة نسخة احتياطية من ملف أو Drive</span>
          <span>استيراد</span>
        </button>
        <input type="file" id="web-backup-input" accept=".json,application/json" onchange="importBackupJSON(event)" hidden />
        <p class="hint-text" style="margin-top:8px;">رقم جهازك: <b id="settings-dev-id"></b> • المجموعة: <b id="settings-group-id">فردي</b> (v2.8)</p>
      </div>
    </section>

    <section id="tab-person-detail" class="tab-view hidden">
      <div class="detail-header">
        <button class="icon-btn" onclick="closePersonDetail()">➡️ رجوع</button>
        <div style="text-align:center;">
          <h2 id="detail-name">اسم الشخص</h2>
          <span id="detail-phone" class="hint-text">0590000000</span>
        </div>
        <div style="display:flex; gap:6px;">
          <a id="detail-call-btn" href="#" class="icon-btn" title="اتصال هاتفي">📞</a>
          <button class="icon-btn" onclick="openEditPersonModal()" title="تعديل">✏️</button>
        </div>
      </div>

      <div id="detail-balance-card" class="detail-card customer-theme">
        <span id="detail-balance-label">الرصيد المستحق</span>
        <div class="detail-amount"><span class="curr-sym">₪</span> <span id="detail-balance">0</span></div>
        <div class="detail-pills">
          <span>الديون/البضاعة: <b id="detail-total-debt">0</b></span>
          <span>الدفعات: <b id="detail-total-paid">0</b></span>
          <span>الموعد: <b id="detail-due-date">غير محدد</b></span>
        </div>
      </div>

      <div class="tx-buttons-row">
        <button class="btn-debt" id="btn-add-debt" onclick="openTxModal('debt')">+ دين</button>
        <button class="btn-pay" onclick="openTxModal('payment')">✓ دفعة</button>
        <button class="btn-return hidden" id="btn-add-return" onclick="openTxModal('return')">↩️ مرتجع</button>
      </div>

      <div class="reminder-bar" onclick="openEditPersonModal()">
        <span>🔔 موعد السداد / تذكير بالمطالبة: <b id="detail-reminder-status">اضغط للتحديد</b></span>
      </div>

      <div class="share-actions-row">
        <button class="btn-outline" onclick="openStatementModal()">📄 كشف PDF</button>
        <button class="btn-outline" onclick="generatePhotoCard()">🖼️ كشف مصوّر</button>
        <button class="btn-whatsapp" onclick="sendWhatsAppReminder()">💬 واتساب</button>
        <button class="btn-outline" onclick="sendSMSReminder()">✉️ SMS</button>
      </div>

      <div class="section-header" style="margin-top:15px;">
        <h3>سجل الحركات</h3>
        <span class="hint-text">اضغط على أي حركة لتعديلها</span>
      </div>
      <div id="person-tx-list" class="list-stack"></div>

      <button type="button" class="btn-outline full-w" style="color:var(--debt-color); border-color:var(--debt-color) !important; margin-top:16px; padding:12px;" onclick="openDeletePersonModal()">🗑️ حذف هذا الملف بالكامل</button>
    </section>
  </main>

  <nav class="bottom-nav">
    <button class="nav-item active" data-tab="home" onclick="switchTab('home')">
      <span class="nav-icon">🏠</span><span>الرئيسية</span>
    </button>
    <button class="nav-item" data-tab="people" onclick="switchTab('people')">
      <span class="nav-icon">👥</span><span>الزبائن والتجار</span>
    </button>
    <button class="fab-add" onclick="openQuickChoiceModal()" title="إضافة">+</button>
    <button class="nav-item" data-tab="reports" onclick="switchTab('reports')">
      <span class="nav-icon">📊</span><span>التقارير</span>
    </button>
    <button class="nav-item" data-tab="settings" onclick="switchTab('settings')">
      <span class="nav-icon">⚙️</span><span>الإعدادات</span>
    </button>
  </nav>

  <div id="modal-bulk-msg" class="modal-backdrop hidden">
    <div class="modal-box">
      <h3 style="margin-bottom:4px; color:#14B896;">📣 رسائل التذكير للزبائن (حسب الجوال)</h3>
      <p class="hint-text" style="margin-bottom:8px;">جميع الزبائن المسجل لهم رقم جوال وعليهم رصيد مستحق:</p>
      <input type="text" id="bulk-search-input" placeholder="🔍 ابحث بالاسم أو رقم الجوال..." oninput="renderBulkMessageList()" style="margin-top:0;" />
      <div id="bulk-msg-list" style="max-height:52vh; overflow-y:auto;"></div>
      <button type="button" class="btn-cancel full-w" style="margin-top:8px;" onclick="closeModals()">إغلاق</button>
    </div>
  </div>

  <div id="modal-close-year" class="modal-backdrop hidden">
    <div class="modal-box">
      <h3 style="margin-bottom:6px; color:#FBBF24; text-align:center;">📦 الأرشيف السنوي وإغلاق السنة</h3>
      <p class="hint-text" style="font-size:12px; line-height:1.6; margin-bottom:10px; text-align:center;">
        نقل حركات الحسابات المسددة بالكامل (الرصيد = 0) إلى الأرشيف، أو استعراض الحركات المؤرشفة واسترجاعها:
      </p>
      <button type="button" class="btn-primary full-w" style="margin-bottom:12px;" onclick="executeYearEndArchive()">📦 أرشفة الحسابات الصفرية الآن</button>
      
      <h4 style="font-size:13px; margin-bottom:6px; color:var(--primary-light);">سجل الحركات المؤرشفة (<span id="archived-tx-total">0</span>):</h4>
      <div id="archived-list-box" style="max-height:38vh; overflow-y:auto; margin-bottom:10px;"></div>
      <button type="button" class="btn-cancel full-w" onclick="closeModals()">إغلاق</button>
    </div>
  </div>

  <div id="modal-confirm-delete" class="modal-backdrop hidden">
    <div class="modal-box" style="text-align:center;">
      <div style="font-size:36px; margin-bottom:8px;">⚠️</div>
      <h3 style="margin-bottom:6px; color:#F87171;">تأكيد حذف الملف</h3>
      <p class="hint-text" style="font-size:13px; margin-bottom:14px;">هل أنت متأكد من حذف هذا الملف وجميع حركاته نهائياً؟ لا يمكن التراجع عن هذا الإجراء.</p>
      <div class="modal-btns">
        <button type="button" class="btn-danger" onclick="confirmDeleteCurrentPerson()">نعم، احذف نهائياً</button>
        <button type="button" class="btn-cancel" onclick="closeModals()">إلغاء</button>
      </div>
    </div>
  </div>

  <div id="modal-quick-choice" class="modal-backdrop hidden">
    <div class="modal-box" style="text-align:center;">
      <h3>ماذا تريد أن تضيف؟</h3>
      <div class="dual-choice-grid">
        <div class="choice-tile choice-cust" onclick="startAddPerson('customer')">
          <span class="tile-icon">👤</span>
          <strong>زبون (مدين)</strong>
          <span>لك عنده مبلغ</span>
        </div>
        <div class="choice-tile choice-supp" onclick="startAddPerson('supplier')">
          <span class="tile-icon">🚚</span>
          <strong>تاجر (مورد)</strong>
          <span>عليك له مبلغ</span>
        </div>
      </div>
      <button class="btn-cancel full-w" style="margin-top:8px;" onclick="closeModals()">إغلاق</button>
    </div>
  </div>

  <div id="modal-person" class="modal-backdrop hidden">
    <div class="modal-box">
      <h3 id="modal-person-title" style="margin-bottom:8px;">إضافة طرف جديد</h3>
      <input type="hidden" id="person-type-input" value="customer" />
      <input type="text" id="person-name-input" placeholder="الاسم الكامل *" />
      <input type="tel" id="person-phone-input" placeholder="رقم الجوال (مثال: 0599123456)" />
      <label class="hint-text">موعد السداد المتوقع (اختياري للتنبيهات)</label>
      <input type="date" id="person-due-input" />
      <div class="modal-btns">
        <button class="btn-primary" onclick="savePerson()">حفظ</button>
        <button class="btn-cancel" onclick="closeModals()">إلغاء</button>
      </div>
    </div>
  </div>

  <div id="modal-pin-settings" class="modal-backdrop hidden">
    <div class="modal-box">
      <h3>🔒 تعيين أو تعديل كلمة السر</h3>
      <p class="hint-text" style="margin:6px 0 10px;">أدخل كلمة سر جديدة (من 4 إلى 6 أرقام) لحماية التطبيق عند فتحه:</p>
      <input type="password" inputmode="numeric" maxlength="6" id="new-pin-input" placeholder="كلمة السر الجديدة" style="text-align:center;font-size:20px;letter-spacing:4px;" />
      <div class="modal-btns">
        <button class="btn-primary" onclick="saveAppPin()">حفظ كلمة السر</button>
        <button class="btn-danger" id="btn-remove-pin" onclick="removeAppPin()">إلغاء القفل</button>
        <button class="btn-cancel" onclick="closeModals()">إلغاء</button>
      </div>
    </div>
  </div>

  <div id="modal-tx" class="modal-backdrop hidden">
    <div class="modal-box">
      <div style="display:flex; justify-content:space-between; align-items:center;">
        <h3 id="modal-tx-title">تسجيل حركة</h3>
        <button type="button" class="copy-mini-btn" style="font-size:12px;" onclick="togglePhoneCalc()">🧮 آلة حاسبة</button>
      </div>

      <div id="phone-calc-box" class="phone-calc-wrap hidden">
        <div class="calc-screen">
          <div class="calc-expr" id="calc-expr-display"></div>
          <div class="calc-res" id="calc-res-display">0</div>
        </div>
        <div class="calc-keys">
          <button type="button" class="c-key clr" onclick="calcClear()">C</button>
          <button type="button" class="c-key op" onclick="calcBackspace()">⌫</button>
          <button type="button" class="c-key op" onclick="calcPress('%')">%</button>
          <button type="button" class="c-key op" onclick="calcPress('/')">÷</button>

          <button type="button" class="c-key" onclick="calcPress('7')">7</button>
          <button type="button" class="c-key" onclick="calcPress('8')">8</button>
          <button type="button" class="c-key" onclick="calcPress('9')">9</button>
          <button type="button" class="c-key op" onclick="calcPress('*')">×</button>

          <button type="button" class="c-key" onclick="calcPress('4')">4</button>
          <button type="button" class="c-key" onclick="calcPress('5')">5</button>
          <button type="button" class="c-key" onclick="calcPress('6')">6</button>
          <button type="button" class="c-key op" onclick="calcPress('-')">−</button>

          <button type="button" class="c-key" onclick="calcPress('1')">1</button>
          <button type="button" class="c-key" onclick="calcPress('2')">2</button>
          <button type="button" class="c-key" onclick="calcPress('3')">3</button>
          <button type="button" class="c-key op" onclick="calcPress('+')">+</button>

          <button type="button" class="c-key" onclick="calcPress('00')">00</button>
          <button type="button" class="c-key" onclick="calcPress('0')">0</button>
          <button type="button" class="c-key" onclick="calcPress('.')">.</button>
          <button type="button" class="c-key eq" onclick="calcEqual()">=</button>
        </div>
      </div>

      <input type="number" id="tx-amount-input" placeholder="المبلغ *" step="0.01" />
      <input type="text" id="tx-note-input" placeholder="ملاحظة / البيان (اختياري)" />
      <div class="note-chips" id="note-chips-box"></div>
      <input type="date" id="tx-date-input" />
      <div class="modal-btns">
        <button class="btn-primary" onclick="saveTransaction()">حفظ</button>
        <button class="btn-danger hidden" id="btn-delete-tx" onclick="deleteTransaction()">حذف</button>
        <button class="btn-cancel" onclick="closeModals()">إلغاء</button>
      </div>
    </div>
  </div>

  <div id="modal-statement" class="modal-backdrop hidden">
    <div class="modal-box">
      <h3 style="margin-bottom:8px;">📄 كشف حساب تفصيلي شامل</h3>
      <div class="filter-chips" id="st-filter-bar">
        <button class="chip active" id="st-chip-all" onclick="setStatementPreset('all', this)">الكل (شامل)</button>
        <button class="chip" id="st-chip-7" onclick="setStatementPreset('7', this)">آخر 7 أيام</button>
        <button class="chip" id="st-chip-30" onclick="setStatementPreset('30', this)">آخر 30 يوماً</button>
      </div>
      <div class="date-range-grid" id="st-date-bar">
        <div>
          <label>من تاريخ:</label>
          <input type="date" id="st-date-from" onchange="applyCustomDateRange()" />
        </div>
        <div>
          <label>إلى تاريخ:</label>
          <input type="date" id="st-date-to" onchange="applyCustomDateRange()" />
        </div>
      </div>
      <div id="printable-statement" class="statement-paper"></div>
      <div class="modal-btns">
        <button class="btn-primary" onclick="printStatement()">🖨️ طباعة / PDF</button>
        <button class="btn-whatsapp" id="st-wa-btn" onclick="sendWhatsAppStatement()">💬 واتساب</button>
        <button class="btn-cancel" onclick="closeModals()">إغلاق</button>
      </div>
    </div>
  </div>

  <div id="modal-photo-card" class="modal-backdrop hidden">
    <div class="modal-box" style="text-align:center;">
      <h3 style="margin-bottom:8px;">🖼️ بطاقة كشف الحساب</h3>
      <img id="photo-card-preview" style="max-width:100%; border-radius:12px; border:1px solid var(--border-color); margin-bottom:10px;" />
      <div class="modal-btns">
        <button class="btn-whatsapp" onclick="sharePhotoCard()">📤 مشاركة على واتساب</button>
        <button class="btn-primary" onclick="savePhotoCard()">⬇️ حفظ</button>
        <button class="btn-cancel" onclick="closeModals()">إغلاق</button>
      </div>
    </div>
  </div>

  <canvas id="card-canvas" class="hidden"></canvas>

  <script>
    const APP_CURRENT_VERSION = "v2.8";

    const firebaseConfig = {
      apiKey: "AIzaSyC4I2G7FQBD6UAhqCLtFR2asjO3GNpwa5g",
      authDomain: "daftari-ccb29.firebaseapp.com",
      projectId: "daftari-ccb29",
      storageBucket: "daftari-ccb29.firebasestorage.app",
      messagingSenderId: "296017353619",
      appId: "1:296017353619:web:c969c19b812c62db73e666",
      measurementId: "G-2H48XSP80V"
    };

    let firestoreDB = null;
    try {
      firebase.initializeApp(firebaseConfig);
      firestoreDB = firebase.firestore();
    } catch (e) {}

    function showToast(msg) {
      const el = document.getElementById("toast");
      el.textContent = msg;
      el.classList.add("show");
      setTimeout(() => el.classList.remove("show"), 2600);
    }

    let myDeviceNum = localStorage.getItem("daftari_dev_num_6");
    if (!myDeviceNum) {
      myDeviceNum = Math.floor(100000 + Math.random() * 900000).toString();
      localStorage.setItem("daftari_dev_num_6", myDeviceNum);
    }

    let currentShopGroup = localStorage.getItem("daftari_shop_group") || "";
    let isSyncingFromCloud = false;

    function logSecurityEvent(eventType, details) {
      if (!firestoreDB) return;
      firestoreDB.collection("security_logs").add({
        deviceCode: myDeviceNum,
        shopName: db.shopName || "غير محدد",
        eventType: eventType,
        details: details,
        timeStr: new Date().toLocaleString("ar-EG"),
        timestamp: Date.now()
      }).catch(() => {});
    }

    let activeBroadcastId = "";
    function dismissAdminBroadcast() {
      if (activeBroadcastId) {
        localStorage.setItem("daftari_seen_msg_" + activeBroadcastId, "1");
      }
      document.getElementById("admin-broadcast-modal").classList.add("hidden");
    }

    function applyForcedUpdate() {
      const targetVer = localStorage.getItem("daftari_target_ver") || APP_CURRENT_VERSION;
      localStorage.setItem("daftari_installed_ver", targetVer);
      if ('caches' in window) {
        caches.keys().then(names => names.forEach(name => caches.delete(name)));
      }
      location.reload(true);
    }

    function uploadCloudBackupSilent() {
      if (!firestoreDB || !myDeviceNum || isSyncingFromCloud) return;
      try {
        const slimDB = { ...db, logo: "" };
        const jsonBackup = JSON.stringify(slimDB);
        if (jsonBackup.length < 850000) {
          firestoreDB.collection("backups").doc(myDeviceNum).set({
            deviceCode: myDeviceNum,
            shopName: db.shopName || "دفتري",
            updatedAt: new Date().toLocaleString("ar-EG"),
            payload: jsonBackup
          }).catch(() => {});

          if (currentShopGroup) {
            firestoreDB.collection("shop_groups").doc(currentShopGroup).set({
              groupId: currentShopGroup,
              updatedBy: myDeviceNum,
              updatedAt: Date.now(),
              payload: jsonBackup
            }).catch(() => {});
          }
        }
      } catch (e) {}
    }

    let groupUnsubscribe = null;
    function watchShopGroupSync(groupId) {
      if (!firestoreDB || !groupId) return;
      if (groupUnsubscribe) groupUnsubscribe();
      groupUnsubscribe = firestoreDB.collection("shop_groups").doc(groupId).onSnapshot((snap) => {
        if (!snap.exists) return;
        const gData = snap.data();
        if (gData.updatedBy !== myDeviceNum && gData.payload) {
          try {
            const parsed = JSON.parse(gData.payload);
            if (parsed.people && parsed.transactions) {
              isSyncingFromCloud = true;
              db = { ...db, people: parsed.people, transactions: parsed.transactions };
              localStorage.setItem("daftari_v2_data", JSON.stringify(db));
              renderAll();
              isSyncingFromCloud = false;
            }
          } catch (e) { isSyncingFromCloud = false; }
        }
      });
    }

    function syncAndWatchDevice() {
      if (!firestoreDB) return;
      const docRef = firestoreDB.collection("devices").doc(myDeviceNum);
      const isAct = localStorage.getItem("daftari_activated_code") === calculateExpectedCode(myDeviceNum).toString();
      const platform = /Android/i.test(navigator.userAgent) ? "Android" : (/iPhone|iPad/i.test(navigator.userAgent) ? "iPhone" : "Web/PC");

      const customersCount = db.people.filter(p => p.type === "customer").length;
      const suppliersCount = db.people.filter(p => p.type === "supplier").length;

      docRef.set({
        deviceCode: myDeviceNum,
        shopName: db.shopName || "غير محدد",
        platform: platform,
        activated: isAct,
        customersCount: customersCount,
        suppliersCount: suppliersCount,
        txCount: db.transactions.length,
        appVersion: APP_CURRENT_VERSION,
        lastSeen: new Date().toLocaleString("ar-EG")
      }, { merge: true }).catch(() => {});

      docRef.onSnapshot((snap) => {
        if (!snap.exists) return;
        const data = snap.data();

        if (data.resetPinNow === true) {
          db.appPin = "";
          localStorage.setItem("daftari_v2_data", JSON.stringify(db));
          document.getElementById("pin-lock-screen").classList.add("hidden");
          docRef.set({ resetPinNow: firebase.firestore.FieldValue.delete() }, { merge: true });
          showToast("🔓 تم إلغاء قفل التطبيق من الإدارة بنجاح");
          renderAll();
        }

        if ((data.shopGroup || "") !== currentShopGroup) {
          currentShopGroup = data.shopGroup || "";
          localStorage.setItem("daftari_shop_group", currentShopGroup);
          document.getElementById("settings-group-id").textContent = currentShopGroup || "فردي";
          if (currentShopGroup) watchShopGroupSync(currentShopGroup);
        }

        if (data.active === false) {
          localStorage.setItem("daftari_remote_blocked", "1");
          document.getElementById("susp-device-num").innerText = myDeviceNum;
          document.getElementById("suspended-screen").classList.remove("hidden");
        } else {
          localStorage.removeItem("daftari_remote_blocked");
          document.getElementById("suspended-screen").classList.add("hidden");
        }

        if (data.directMessage && data.directMessageId && !localStorage.getItem("daftari_seen_msg_" + data.directMessageId)) {
          activeBroadcastId = data.directMessageId;
          document.getElementById("broadcast-title").textContent = "📩 رسالة خاصة لمحلكم من الإدارة";
          document.getElementById("broadcast-body").textContent = data.directMessage;
          document.getElementById("admin-broadcast-modal").classList.remove("hidden");
        }

        if (data.restoreFromCode) {
          const sourceCode = data.restoreFromCode;
          firestoreDB.collection("backups").doc(sourceCode).get().then((bSnap) => {
            if (bSnap.exists && bSnap.data().payload) {
              const restored = JSON.parse(bSnap.data().payload);
              if (restored.people && restored.transactions) {
                db = restored;
                localStorage.setItem("daftari_v2_data", JSON.stringify(db));
                renderAll();
                showToast("☁️ تم استرجاع بياناتك من السحابة بنجاح!");
              }
            }
            docRef.set({ restoreFromCode: firebase.firestore.FieldValue.delete() }, { merge: true });
          });
        }
      }, () => {});

      firestoreDB.collection("system").doc("config").onSnapshot((sysSnap) => {
        if (!sysSnap.exists) return;
        const cfg = sysSnap.data();

        if (cfg.maintenanceMode === true) {
          document.getElementById("maintenance-msg-text").textContent = cfg.maintenanceMessage || "جاري ترقية الخوادم، سنعود خلال دقائق.";
          document.getElementById("maintenance-screen").classList.remove("hidden");
        } else {
          document.getElementById("maintenance-screen").classList.add("hidden");
        }

        if (cfg.broadcastMessage && cfg.broadcastId && !localStorage.getItem("daftari_seen_msg_" + cfg.broadcastId)) {
          activeBroadcastId = cfg.broadcastId;
          document.getElementById("broadcast-title").textContent = "📢 إعلان عام من إدارة دفتري";
          document.getElementById("broadcast-body").textContent = cfg.broadcastMessage;
          document.getElementById("admin-broadcast-modal").classList.remove("hidden");
        }

        const installedVer = localStorage.getItem("daftari_installed_ver") || APP_CURRENT_VERSION;
        if (cfg.forceUpdate === true && cfg.latestVersion && cfg.latestVersion !== installedVer) {
          localStorage.setItem("daftari_target_ver", cfg.latestVersion);
          document.getElementById("new-version-badge").textContent = cfg.latestVersion;
          document.getElementById("force-update-screen").classList.remove("hidden");
        } else {
          document.getElementById("force-update-screen").classList.add("hidden");
        }
      }, () => {});
    }

    function calculateExpectedCode(devNumStr) {
      var num = parseInt(devNumStr, 10);
      return ((num * 7919) + 202697) % 900000 + 100000;
    }

    function checkActivation() {
      if (localStorage.getItem("daftari_remote_blocked") === "1") {
        document.getElementById("susp-device-num").innerText = myDeviceNum;
        document.getElementById("suspended-screen").classList.remove("hidden");
        return;
      }
      const savedCode = localStorage.getItem("daftari_activated_code");
      const expected = calculateExpectedCode(myDeviceNum).toString();
      if (savedCode === expected) {
        document.getElementById("activation-screen").classList.add("hidden");
        if (db.appPin) {
          document.getElementById("pin-lock-screen").classList.remove("hidden");
        } else if (!db.onboarded) {
          document.getElementById("onboarding-screen").classList.remove("hidden");
        }
      } else {
        document.getElementById("act-device-num").innerText = myDeviceNum;
        document.getElementById("activation-screen").classList.remove("hidden");
      }
    }

    function verifyActivationCode() {
      const inputVal = document.getElementById("act-code-input").value.trim();
      const expected = calculateExpectedCode(myDeviceNum).toString();
      if (inputVal === expected) {
        localStorage.setItem("daftari_activated_code", expected);
        document.getElementById("activation-screen").classList.add("hidden");
        if (!db.onboarded) document.getElementById("onboarding-screen").classList.remove("hidden");
        syncAndWatchDevice();
        showToast("تم تفعيل التطبيق بنجاح! 🎉");
      } else {
        logSecurityEvent("محاولة تفعيل خاطئة ⚠️", `أدخل الكود (${inputVal}) لجهاز #${myDeviceNum}`);
        showToast("⚠️ كود التفعيل غير صحيح");
      }
    }

    function unlockAppWithPin() {
      const val = document.getElementById("pin-unlock-input").value.trim();
      if (val === db.appPin) {
        document.getElementById("pin-lock-screen").classList.add("hidden");
        if (!db.onboarded) document.getElementById("onboarding-screen").classList.remove("hidden");
      } else {
        showToast("⚠️ كلمة السر غير صحيحة!");
      }
    }

    function copyMyDeviceNum() {
      if (navigator.clipboard) {
        navigator.clipboard.writeText(myDeviceNum).then(() => showToast("تم نسخ رقم جهازك: " + myDeviceNum));
      } else {
        showToast("رقم جهازك: " + myDeviceNum);
      }
    }

    let db = JSON.parse(localStorage.getItem("daftari_v2_data")) || {
      onboarded: false,
      shopName: "دفتري",
      currency: "₪",
      logo: "",
      theme: "dark",
      appPin: "",
      people: [],
      transactions: [],
      archivedTransactions: [],
      quickNotes: ["بضاعة", "دفعة نقدية", "مواد تموينية", "حساب سابق"]
    };

    let currentPersonType = "customer";
    let currentSort = "recent";
    let activePersonId = null;
    let editingPersonId = null;
    let editingTxId = null;
    let activeTxType = "debt";
    let lastCardDataUrl = "";
    let statementMode = "person";

    function saveDB() {
      try {
        localStorage.setItem("daftari_v2_data", JSON.stringify(db));
      } catch (e) {
        showToast("⚠️ مساحة التخزين ممتلئة، جرّب حذف الشعار");
      }
      renderAll();
      syncAndWatchDevice();
      uploadCloudBackupSilent();
    }

    window.addEventListener("load", () => {
      document.getElementById("today-date").textContent = new Date().toLocaleDateString("ar-EG", { weekday: "long", year: "numeric", month: "numeric", day: "numeric" });
      document.getElementById("settings-dev-id").textContent = myDeviceNum;
      document.getElementById("settings-group-id").textContent = currentShopGroup || "فردي";
      if (currentShopGroup) watchShopGroupSync(currentShopGroup);
      applyTheme();
      renderAll();
      checkActivation();
      syncAndWatchDevice();
    });

    document.querySelectorAll(".curr-btn").forEach(btn => {
      btn.addEventListener("click", () => {
        document.querySelectorAll(".curr-btn").forEach(b => b.classList.remove("active"));
        btn.classList.add("active");
        db.currency = btn.dataset.curr;
      });
    });

    function completeOnboarding() {
      const name = document.getElementById("setup-shop-name").value.trim();
      if (name) db.shopName = name;
      db.onboarded = true;
      document.getElementById("onboarding-screen").classList.add("hidden");
      saveDB();
      showToast("أهلاً بك في دفترك الجديد ✨");
    }

    function toggleTheme() {
      db.theme = db.theme === "dark" ? "light" : "dark";
      applyTheme();
      saveDB();
    }

    function applyTheme() {
      const isLight = db.theme === "light";
      document.body.className = isLight ? "light-mode" : "dark-mode";
      document.getElementById("theme-icon").textContent = isLight ? "🌙" : "☀️";
      const lbl = document.getElementById("theme-status-label");
      if (lbl) lbl.textContent = isLight ? "وضع نهاري مضيء" : "وضع ليلي مريح";
    }

    function hideAmountsToggle() { document.body.classList.toggle("hide-nums"); }

    function switchTab(tabName, subType = null) {
      document.querySelectorAll(".tab-view").forEach(s => s.classList.add("hidden"));
      document.querySelectorAll(".nav-item").forEach(n => n.classList.remove("active"));
      document.getElementById(`tab-${tabName}`).classList.remove("hidden");
      const navBtn = document.querySelector(`.nav-item[data-tab="${tabName}"]`);
      if (navBtn) navBtn.classList.add("active");
      if (tabName === "people" && subType) setPersonTypeFilter(subType);
      renderAll();
    }

    function goToLateFilter() {
      switchTab("people", "customer");
      setSortFilter("late", document.querySelector('.chip[data-sort="late"]'));
    }

    function getPersonStats(personId) {
      const txs = db.transactions.filter(t => t.personId === personId);
      let totalDebt = 0, totalPaid = 0;
      txs.forEach(t => {
        if (t.type === "debt") totalDebt += Number(t.amount);
        else totalPaid += Number(t.amount);
      });
      return { totalDebt, totalPaid, balance: totalDebt - totalPaid, count: txs.length };
    }

    function renderAll() {
      document.getElementById("display-shop-name").textContent = db.shopName;
      document.getElementById("set-shop-name").value = db.shopName;
      document.getElementById("set-currency").value = db.currency;
      document.querySelectorAll(".curr-sym").forEach(el => el.textContent = db.currency);
      document.getElementById("pin-status-label").textContent = db.appPin ? "مفعّلة 🔒 (اضغط للتعديل)" : "غير مفعّلة (اضغط للتعيين)";

      const archCount = (db.archivedTransactions || []).length;
      document.getElementById("archive-count-label").textContent = `مؤرشف: ${archCount}`;

      const logoPreviewBox = document.getElementById("logo-preview-box");
      const btnRemoveLogo = document.getElementById("btn-remove-logo");
      if (db.logo) {
        document.getElementById("logo-preview-img").src = db.logo;
        logoPreviewBox.classList.remove("hidden");
        btnRemoveLogo.classList.remove("hidden");
      } else {
        logoPreviewBox.classList.add("hidden");
        btnRemoveLogo.classList.add("hidden");
      }

      const todayStr = new Date().toISOString().split("T")[0];
      let custTotal = 0, suppTotal = 0, custWithDebt = 0, lateCount = 0;
      let todayDebts = 0, todayPayments = 0, lateSuppliers = 0;

      db.people.forEach(p => {
        const st = getPersonStats(p.id);
        const isLate = p.dueDate && p.dueDate < todayStr && st.balance > 0;
        if (p.type === "customer") {
          custTotal += st.balance;
          if (st.balance > 0) custWithDebt++;
          if (isLate) lateCount++;
        } else {
          suppTotal += st.balance;
          if (isLate || (p.dueDate === todayStr && st.balance > 0)) lateSuppliers++;
        }
      });

      db.transactions.forEach(t => {
        if (t.date === todayStr) {
          if (t.type === "debt") todayDebts += Number(t.amount);
          else todayPayments += Number(t.amount);
        }
      });

      const net = custTotal - suppTotal;
      document.getElementById("total-customers-debt").textContent = custTotal.toLocaleString();
      document.getElementById("customers-count-badge").textContent = `${custWithDebt} زبوناً عليهم ديون`;
      document.getElementById("total-suppliers-debt").textContent = suppTotal.toLocaleString();
      document.getElementById("net-balance").textContent = net.toLocaleString();
      document.getElementById("today-debts").textContent = todayDebts.toLocaleString();
      document.getElementById("today-payments").textContent = todayPayments.toLocaleString();
      document.getElementById("late-count").textContent = lateCount;

      const alertBanner = document.getElementById("suppliers-alert-banner");
      if (lateSuppliers > 0) {
        alertBanner.classList.remove("hidden");
        document.getElementById("suppliers-alert-text").textContent = `${lateSuppliers} تجار عليك سدادهم اليوم أو تأخرت عنهم`;
      } else alertBanner.classList.add("hidden");

      document.getElementById("rep-cust-total").textContent = `${custTotal} ${db.currency}`;
      document.getElementById("rep-supp-total").textContent = `${suppTotal} ${db.currency}`;
      document.getElementById("rep-net").textContent = `${net} ${db.currency}`;
      document.getElementById("rep-tx-count").textContent = db.transactions.length;

      renderQuickPeople();
      renderTopDebts();
      renderPeopleList();
      renderAllTransactions();
    }

    function startVoiceSearch() {
      const SpeechRec = window.SpeechRecognition || window.webkitSpeechRecognition;
      if (!SpeechRec) return showToast("⚠️ البحث الصوتي غير مدعوم في هذا المتصفح");
      const rec = new SpeechRec();
      rec.lang = "ar-SA";
      const btn = document.getElementById("voice-search-btn");
      btn.classList.add("listening");
      showToast("🎤 تحدّث الآن باسم الزبون...");

      rec.onresult = (e) => {
        const transcript = e.results[0][0].transcript;
        document.getElementById("search-input").value = transcript;
        renderPeopleList();
        showToast(`🔍 بحث عن: ${transcript}`);
      };
      rec.onerror = () => showToast("⚠️ لم يتم التقاط الصوت، حاول مجدداً");
      rec.onend = () => btn.classList.remove("listening");
      rec.start();
    }

    let calcExpr = "";
    function togglePhoneCalc() {
      document.getElementById("phone-calc-box").classList.toggle("hidden");
    }
    function calcPress(ch) {
      calcExpr += ch;
      document.getElementById("calc-expr-display").textContent = calcExpr;
      try {
        const clean = calcExpr.replace(/%/g, "/100");
        const val = Function('"use strict";return (' + clean + ')')();
        if (!isNaN(val) && isFinite(val)) {
          document.getElementById("calc-res-display").textContent = Math.round(val * 100) / 100;
        }
      } catch (e) {}
    }
    function calcBackspace() {
      calcExpr = calcExpr.slice(0, -1);
      document.getElementById("calc-expr-display").textContent = calcExpr;
      if (!calcExpr) document.getElementById("calc-res-display").textContent = "0";
    }
    function calcClear() {
      calcExpr = "";
      document.getElementById("calc-expr-display").textContent = "";
      document.getElementById("calc-res-display").textContent = "0";
    }
    function calcEqual() {
      try {
        const clean = calcExpr.replace(/%/g, "/100");
        const val = Math.round(Function('"use strict";return (' + clean + ')')() * 100) / 100;
        if (!isNaN(val) && isFinite(val)) {
          document.getElementById("calc-res-display").textContent = val;
          document.getElementById("tx-amount-input").value = val;
          calcExpr = val.toString();
          document.getElementById("calc-expr-display").textContent = calcExpr;
        }
      } catch (e) { showToast("⚠️ عملية حسابية غير مكتملة"); }
    }

    function openBulkMessageModal() {
      document.getElementById("bulk-search-input").value = "";
      renderBulkMessageList();
      document.getElementById("modal-bulk-msg").classList.remove("hidden");
    }

    function renderBulkMessageList() {
      const q = document.getElementById("bulk-search-input").value.trim().toLowerCase();
      const customersWithPhone = db.people
        .filter(p => p.type === "customer" && p.phone && p.phone.trim() !== "")
        .map(p => ({ ...p, stats: getPersonStats(p.id) }))
        .filter(p => p.stats.balance > 0)
        .filter(p => p.name.toLowerCase().includes(q) || p.phone.includes(q))
        .sort((a, b) => b.stats.balance - a.stats.balance);

      const box = document.getElementById("bulk-msg-list");
      if (!customersWithPhone.length) {
        box.innerHTML = `<p class="hint-text" style="text-align:center; padding:20px;">لا يوجد زبائن مسجّل لهم رقم جوال وعليهم رصيد حالياً.</p>`;
      } else {
        box.innerHTML = customersWithPhone.map(p => `
          <div class="late-item-card">
            <div class="late-item-top">
              <div>
                <strong>${p.name}</strong>
                <span class="hint-text" style="display:block;">📞 ${p.phone}</span>
              </div>
              <strong style="color:#E11D48; font-size:15px;">${p.stats.balance} ${db.currency}</strong>
            </div>
            <div class="late-item-btns">
              <button class="btn-whatsapp" onclick="sendBulkCustomerWA('${p.id}')">💬 إرسال واتساب</button>
              <button class="btn-outline" onclick="sendBulkCustomerSMS('${p.id}')">✉️ إرسال SMS</button>
            </div>
          </div>`).join("");
      }
    }

    function sendBulkCustomerWA(personId) {
      const p = db.people.find(x => x.id === personId);
      const st = getPersonStats(personId);
      if (!p || !p.phone) return showToast("⚠️ لا يوجد رقم جوال مسجل");
      const cleanPhone = p.phone.replace(/^0/, "970").replace(/\D/g, "");
      const msg = `مرحباً ${p.name}، تحية طيبة من *${db.shopName}*.\nنود تذكيركم بأن الرصيد المستحق في حسابكم هو: *${st.balance} ${db.currency}*.\nشكراً لتعاونكم.`;
      window.open(`https://wa.me/${cleanPhone}?text=${encodeURIComponent(msg)}`, "_blank");
    }

    function sendBulkCustomerSMS(personId) {
      const p = db.people.find(x => x.id === personId);
      const st = getPersonStats(personId);
      if (!p || !p.phone) return showToast("⚠️ لا يوجد رقم جوال مسجل");
      const msg = `مرحباً ${p.name}، تحية طيبة من ${db.shopName}. الرصيد المستحق لديكم هو ${st.balance} ${db.currency}.`;
      window.open(`sms:${p.phone}?body=${encodeURIComponent(msg)}`, "_self");
    }

    function openCloseYearModal() {
      renderArchiveList();
      document.getElementById("modal-close-year").classList.remove("hidden");
    }

    function renderArchiveList() {
      const arch = db.archivedTransactions || [];
      document.getElementById("archived-tx-total").textContent = arch.length;
      const box = document.getElementById("archived-list-box");
      if (!arch.length) {
        box.innerHTML = `<p class="hint-text" style="text-align:center; padding:12px;">الأرشيف فارغ حالياً</p>`;
        return;
      }
      box.innerHTML = [...arch].reverse().map(t => {
        const p = db.people.find(x => x.id === t.personId);
        return `
          <div class="late-item-card" style="display:flex; justify-content:space-between; align-items:center;">
            <div>
              <strong>${p ? p.name : 'طرف محذوف'}</strong> (${t.amount} ${db.currency})
              <span class="hint-text" style="display:block;">${t.date} ${t.note ? '• ' + t.note : ''}</span>
            </div>
            <button type="button" class="copy-mini-btn" style="font-size:11px;" onclick="restoreArchivedTx('${t.id}')">↩️ استرجاع</button>
          </div>`;
      }).join("");
    }

    function restoreArchivedTx(txId) {
      const idx = (db.archivedTransactions || []).findIndex(t => t.id === txId);
      if (idx === -1) return;
      const [tx] = db.archivedTransactions.splice(idx, 1);
      db.transactions.push(tx);
      saveDB();
      renderArchiveList();
      showToast("↩️ تم استرجاع الحركة إلى الدفتر النشط");
    }

    function executeYearEndArchive() {
      if (!db.archivedTransactions) db.archivedTransactions = [];
      const zeroBalanceIds = new Set();
      db.people.forEach(p => {
        const st = getPersonStats(p.id);
        if (st.balance === 0 && st.count > 0) zeroBalanceIds.add(p.id);
      });

      if (zeroBalanceIds.size === 0) {
        return showToast("لا توجد حسابات مسددة بالكامل للأرشفة حالياً");
      }

      const toArchive = db.transactions.filter(t => zeroBalanceIds.has(t.personId));
      db.archivedTransactions.push(...toArchive);
      db.transactions = db.transactions.filter(t => !zeroBalanceIds.has(t.personId));

      logSecurityEvent("إغلاق سنة مالية وأرشفة 📦", `تمت أرشفة ${toArchive.length} حركة مسددة`);
      saveDB();
      renderArchiveList();
      showToast(`📦 تمت أرشفة ${toArchive.length} حركة بنجاح!`);
    }

    function renderQuickPeople() {
      const grid = document.getElementById("quick-people-grid");
      const recent = [...db.people].slice(-8).reverse();
      grid.innerHTML = recent.length ? recent.map(p => `
        <div class="quick-item" onclick="openPersonDetail('${p.id}')">
          <div class="avatar-circle">${p.name.charAt(0)}</div><span>${p.name}</span>
        </div>`).join("") : `<p class="hint-text" style="grid-column:1/-1;">اضغط "+" لبدء التسجيل</p>`;
    }

    function renderTopDebts() {
      const list = document.getElementById("top-debts-list");
      const sorted = db.people.map(p => ({ ...p, stats: getPersonStats(p.id) })).filter(p => p.stats.balance > 0).sort((a, b) => b.stats.balance - a.stats.balance).slice(0, 5);
      list.innerHTML = sorted.length ? sorted.map(p => `
        <div class="person-row" onclick="openPersonDetail('${p.id}')">
          <div class="person-row-right">
            <div class="avatar-circle">${p.name.charAt(0)}</div>
            <div class="person-meta"><h4>${p.name}</h4><span>${p.type === 'customer' ? 'زبون (لك عليه)' : 'تاجر (عليك له)'}</span></div>
          </div>
          <div class="person-bal ${p.type === 'customer' ? 'bal-debt' : 'bal-supp'} sensitive">${p.stats.balance} ${db.currency}</div>
        </div>`).join("") : `<p class="hint-text">لا توجد ديون نشطة حالياً</p>`;
    }

    function setPersonTypeFilter(type) {
      currentPersonType = type;
      document.getElementById("seg-customer").classList.toggle("active", type === "customer");
      document.getElementById("seg-supplier").classList.toggle("active", type === "supplier");
      renderPeopleList();
    }

    function setSortFilter(sort, el) {
      currentSort = sort;
      document.querySelectorAll(".filter-chips .chip").forEach(c => c.classList.remove("active"));
      if (el) el.classList.add("active");
      renderPeopleList();
    }

    function renderPeopleList() {
      const query = document.getElementById("search-input").value.trim().toLowerCase();
      const todayStr = new Date().toISOString().split("T")[0];
      let filtered = db.people.filter(p => p.type === currentPersonType).filter(p => p.name.toLowerCase().includes(query) || (p.phone && p.phone.includes(query))).map(p => ({ ...p, stats: getPersonStats(p.id) }));

      if (currentSort === "highest") filtered.sort((a, b) => b.stats.balance - a.stats.balance);
      else if (currentSort === "alpha") filtered.sort((a, b) => a.name.localeCompare(b.name, "ar"));
      else if (currentSort === "late") filtered = filtered.filter(p => p.dueDate && p.dueDate < todayStr && p.stats.balance > 0);
      else filtered.reverse();

      const container = document.getElementById("people-full-list");
      container.innerHTML = filtered.length ? filtered.map(p => {
        const isLate = p.dueDate && p.dueDate < todayStr && p.stats.balance > 0;
        return `
          <div class="person-row" onclick="openPersonDetail('${p.id}')">
            <div class="person-row-right">
              <div class="avatar-circle">${p.name.charAt(0)}</div>
              <div class="person-meta"><h4>${p.name} ${isLate ? '⚠️' : ''}</h4><span>${p.phone || 'بدون رقم'} ${p.dueDate ? '• موعد: ' + p.dueDate : ''}</span></div>
            </div>
            <div class="person-bal ${p.stats.balance === 0 ? 'bal-zero' : (p.type === 'customer' ? 'bal-debt' : 'bal-supp')} sensitive">${p.stats.balance} ${db.currency}</div>
          </div>`;
      }).join("") : `<p class="hint-text" style="text-align:center;padding:20px;">لا توجد نتائج مطابقة</p>`;
    }

    function openQuickChoiceModal() {
      document.getElementById("modal-quick-choice").classList.remove("hidden");
    }

    function startAddPerson(type) {
      closeModals();
      editingPersonId = null;
      document.getElementById("person-type-input").value = type;
      document.getElementById("modal-person-title").textContent = type === "customer" ? "👤 إضافة زبون" : "🚚 إضافة تاجر";
      document.getElementById("person-name-input").value = "";
      document.getElementById("person-phone-input").value = "";
      document.getElementById("person-due-input").value = "";
      document.getElementById("modal-person").classList.remove("hidden");
    }

    function openEditPersonModal() {
      const p = db.people.find(x => x.id === activePersonId);
      if (!p) return;
      editingPersonId = p.id;
      document.getElementById("modal-person-title").textContent = "تعديل البيانات";
      document.getElementById("person-type-input").value = p.type;
      document.getElementById("person-name-input").value = p.name;
      document.getElementById("person-phone-input").value = p.phone || "";
      document.getElementById("person-due-input").value = p.dueDate || "";
      document.getElementById("modal-person").classList.remove("hidden");
    }

    function savePerson() {
      const type = document.getElementById("person-type-input").value;
      const name = document.getElementById("person-name-input").value.trim();
      const phone = document.getElementById("person-phone-input").value.trim();
      const dueDate = document.getElementById("person-due-input").value;
      if (!name) return showToast("⚠️ يرجى إدخال الاسم");

      if (editingPersonId) {
        const idx = db.people.findIndex(x => x.id === editingPersonId);
        db.people[idx] = { ...db.people[idx], type, name, phone, dueDate };
        showToast("تم تحديث البيانات ✓");
      } else {
        const newPerson = { id: "P-" + Date.now(), type, name, phone, dueDate };
        db.people.push(newPerson);
        activePersonId = newPerson.id;
        showToast("تمت الإضافة بنجاح ✓");
      }
      closeModals();
      saveDB();
      if (activePersonId) openPersonDetail(activePersonId);
    }

    function openDeletePersonModal() {
      if (!activePersonId) return;
      document.getElementById("modal-confirm-delete").classList.remove("hidden");
    }

    function confirmDeleteCurrentPerson() {
      if (!activePersonId) return;
      const p = db.people.find(x => x.id === activePersonId);
      const st = getPersonStats(activePersonId);
      logSecurityEvent("حذف ملف طرف بالكامل 🗑️", `حذف (${p ? p.name : ''}) وكان رصيده (${st.balance} ${db.currency})`);

      db.people = db.people.filter(x => x.id !== activePersonId);
      db.transactions = db.transactions.filter(t => t.personId !== activePersonId);
      activePersonId = null;
      closeModals();
      saveDB();
      showToast("تم حذف الملف بالكامل ✓");
      closePersonDetail();
    }

    function openPersonDetail(id) {
      activePersonId = id;
      const p = db.people.find(x => x.id === id);
      if (!p) return;
      document.querySelectorAll(".tab-view").forEach(s => s.classList.add("hidden"));
      document.getElementById("tab-person-detail").classList.remove("hidden");

      const st = getPersonStats(id);
      document.getElementById("detail-name").textContent = p.name;
      document.getElementById("detail-phone").textContent = p.phone || "لا يوجد رقم هاتف";
      const callBtn = document.getElementById("detail-call-btn");
      if (p.phone) {
        callBtn.href = `tel:${p.phone}`;
        callBtn.classList.remove("hidden");
      } else {
        callBtn.classList.add("hidden");
      }

      document.getElementById("detail-balance").textContent = st.balance;
      document.getElementById("detail-total-debt").textContent = st.totalDebt;
      document.getElementById("detail-total-paid").textContent = st.totalPaid;
      document.getElementById("detail-due-date").textContent = p.dueDate || "غير محدد";
      document.getElementById("detail-reminder-status").textContent = p.dueDate || "اضغط لتحديد موعد السداد";

      const card = document.getElementById("detail-balance-card");
      const btnDebt = document.getElementById("btn-add-debt");
      const btnReturn = document.getElementById("btn-add-return");

      if (p.type === "customer") {
        card.className = "detail-card customer-theme";
        document.getElementById("detail-balance-label").textContent = "الرصيد المستحق على الزبون";
        btnDebt.textContent = "+ دين";
        btnReturn.classList.add("hidden");
      } else {
        card.className = "detail-card supplier-theme";
        document.getElementById("detail-balance-label").textContent = "المستحق للتاجر (عليك)";
        btnDebt.textContent = "+ بضاعة / فاتورة";
        btnReturn.classList.remove("hidden");
      }

      const txs = db.transactions.filter(t => t.personId === id).reverse();
      document.getElementById("person-tx-list").innerHTML = txs.length ? txs.map(t => {
        const label = t.type === "debt" ? (p.type === "customer" ? "دين" : "بضاعة") : (t.type === "return" ? "مرتجع" : "دفعة");
        return `
          <div class="person-row" onclick="openEditTxModal('${t.id}')">
            <div class="person-meta"><h4>${label} ${t.note ? '• ' + t.note : ''}</h4><span>${t.date}</span></div>
            <div class="person-bal ${t.type === 'debt' ? 'bal-debt' : 'bal-zero'}">${t.type === 'debt' ? '+' : '-'}${t.amount} ${db.currency}</div>
          </div>`;
      }).join("") : `<p class="hint-text">لا توجد حركات مسجلة لهذا الطرف</p>`;
    }

    function closePersonDetail() { switchTab("people", currentPersonType); }

    function renderNoteChips() {
      const notes = db.quickNotes || ["بضاعة", "دفعة نقدية", "مواد تموينية"];
      document.getElementById("note-chips-box").innerHTML = notes.map(n =>
        `<button type="button" class="note-chip" onclick="document.getElementById('tx-note-input').value='${n}'">${n}</button>`
      ).join("");
    }

    function openTxModal(type) {
      editingTxId = null;
      activeTxType = type;
      calcClear();
      document.getElementById("phone-calc-box").classList.add("hidden");
      document.getElementById("modal-tx-title").textContent = type === "debt" ? "تسجيل دين / بضاعة" : (type === "return" ? "تسجيل مرتجع" : "تسجيل دفعة سداد");
      document.getElementById("tx-amount-input").value = "";
      document.getElementById("tx-note-input").value = "";
      document.getElementById("tx-date-input").value = new Date().toISOString().split("T")[0];
      document.getElementById("btn-delete-tx").classList.add("hidden");
      renderNoteChips();
      document.getElementById("modal-tx").classList.remove("hidden");
    }

    function openEditTxModal(txId) {
      const tx = db.transactions.find(x => x.id === txId);
      if (!tx) return;
      editingTxId = tx.id;
      activeTxType = tx.type;
      calcClear();
      document.getElementById("phone-calc-box").classList.add("hidden");
      document.getElementById("modal-tx-title").textContent = "تعديل الحركة";
      document.getElementById("tx-amount-input").value = tx.amount;
      document.getElementById("tx-note-input").value = tx.note || "";
      document.getElementById("tx-date-input").value = tx.date;
      document.getElementById("btn-delete-tx").classList.remove("hidden");
      renderNoteChips();
      document.getElementById("modal-tx").classList.remove("hidden");
    }

    function saveTransaction() {
      const amount = parseFloat(document.getElementById("tx-amount-input").value);
      const note = document.getElementById("tx-note-input").value.trim();
      const date = document.getElementById("tx-date-input").value || new Date().toISOString().split("T")[0];
      if (!amount || amount <= 0) return showToast("⚠️ يرجى إدخال مبلغ صحيح");

      if (note) {
        if (!db.quickNotes) db.quickNotes = [];
        if (!db.quickNotes.includes(note)) {
          db.quickNotes.unshift(note);
          if (db.quickNotes.length > 5) db.quickNotes.pop();
        }
      }

      if (editingTxId) {
        const idx = db.transactions.findIndex(x => x.id === editingTxId);
        db.transactions[idx] = { ...db.transactions[idx], amount, note, date };
        showToast("تم تعديل الحركة ✓");
      } else {
        db.transactions.push({ id: "TX-" + Date.now(), personId: activePersonId, type: activeTxType, amount, note, date });
        showToast("تم تسجيل الحركة ✓");
      }
      closeModals();
      saveDB();
      openPersonDetail(activePersonId);
    }

    function deleteTransaction() {
      if (!editingTxId) return;
      db.transactions = db.transactions.filter(x => x.id !== editingTxId);
      closeModals();
      saveDB();
      openPersonDetail(activePersonId);
      showToast("تم حذف الحركة ✓");
    }

    function openPinSettingsModal() {
      document.getElementById("new-pin-input").value = db.appPin || "";
      document.getElementById("btn-remove-pin").style.display = db.appPin ? "block" : "none";
      document.getElementById("modal-pin-settings").classList.remove("hidden");
    }

    function saveAppPin() {
      const pin = document.getElementById("new-pin-input").value.trim();
      if (pin.length < 4) return showToast("⚠️ أدخل 4 أرقام على الأقل");
      db.appPin = pin;
      closeModals();
      saveDB();
      showToast("تم حفظ كلمة سر التطبيق 🔒");
    }

    function removeAppPin() {
      db.appPin = "";
      closeModals();
      saveDB();
      showToast("تم إلغاء كلمة سر التطبيق");
    }

    function openStatementModal() {
      statementMode = "person";
      document.getElementById("st-filter-bar").classList.remove("hidden");
      document.getElementById("st-date-bar").classList.remove("hidden");
      document.getElementById("st-wa-btn").classList.remove("hidden");
      document.getElementById("st-date-from").value = "";
      document.getElementById("st-date-to").value = "";
      document.querySelectorAll("#modal-statement .chip").forEach(c => c.classList.remove("active"));
      document.getElementById("st-chip-all").classList.add("active");
      renderStatementPaper();
      document.getElementById("modal-statement").classList.remove("hidden");
    }

    function openGeneralReportStatement() {
      statementMode = "general";
      document.getElementById("st-filter-bar").classList.remove("hidden");
      document.getElementById("st-date-bar").classList.remove("hidden");
      document.getElementById("st-wa-btn").classList.add("hidden");
      document.getElementById("st-date-from").value = "";
      document.getElementById("st-date-to").value = "";
      document.querySelectorAll("#modal-statement .chip").forEach(c => c.classList.remove("active"));
      document.getElementById("st-chip-all").classList.add("active");
      renderGeneralReportPaper();
      document.getElementById("modal-statement").classList.remove("hidden");
    }

    function renderGeneralReportPaper() {
      const fromDate = document.getElementById("st-date-from").value;
      const toDate = document.getElementById("st-date-to").value;

      let periodLabel = "تقرير مالي شامل لجميع الفترات";
      if (fromDate && toDate) periodLabel = `من تاريخ: ${fromDate} إلى تاريخ: ${toDate}`;
      else if (fromDate) periodLabel = `من تاريخ: ${fromDate} حتى اليوم`;
      else if (toDate) periodLabel = `حتى تاريخ: ${toDate}`;

      let custTotal = 0, suppTotal = 0;
      const peopleSummary = db.people.map(p => {
        let txs = db.transactions.filter(t => t.personId === p.id);
        if (fromDate) txs = txs.filter(t => t.date >= fromDate);
        if (toDate) txs = txs.filter(t => t.date <= toDate);

        let debt = 0, paid = 0;
        txs.forEach(t => {
          if (t.type === "debt") debt += Number(t.amount);
          else paid += Number(t.amount);
        });
        const bal = debt - paid;
        if (p.type === "customer") custTotal += bal;
        else suppTotal += bal;
        return { ...p, bal, txCount: txs.length };
      }).filter(p => p.bal !== 0 || p.txCount > 0);

      const net = custTotal - suppTotal;
      const peopleRows = peopleSummary.map((p, i) => `
        <tr style="border-bottom:1px solid #e2e8f0; background:${i % 2 === 0 ? '#ffffff' : '#f8fafc'};">
          <td style="padding:6px 4px;">${p.name}</td>
          <td style="padding:6px 4px;">${p.type === 'customer' ? 'زبون (لك)' : 'تاجر (عليك)'}</td>
          <td style="padding:6px 4px; font-weight:bold; color:${p.type === 'customer' ? '#be123c' : '#1d4ed8'};">${p.bal} ${db.currency}</td>
        </tr>`).join("");

      document.getElementById("printable-statement").innerHTML = `
        <div style="text-align:center; border-bottom:2px solid #0B876B; padding-bottom:8px; margin-bottom:10px;">
          ${db.logo ? `<img src="${db.logo}" style="max-height:50px; margin-bottom:4px;"/><br>` : ''}
          <h3 style="margin:0; color:#0B876B; font-size:17px;">${db.shopName}</h3>
          <div style="font-size:13px; font-weight:bold; margin-top:2px;">التقرير المالي الشامل (الزبائن والتجار)</div>
          <div style="font-size:11px; color:#475569;">${periodLabel}</div>
        </div>
        <table style="width:100%; border-collapse:collapse; margin:8px 0; text-align:right; font-size:12px;">
          <thead>
            <tr style="background:#0B876B; color:#fff;">
              <th style="padding:6px 4px;">الاسم</th>
              <th style="padding:6px 4px;">التصنيف</th>
              <th style="padding:6px 4px;">الرصيد خلال الفترة</th>
            </tr>
          </thead>
          <tbody>${peopleRows || '<tr><td colspan="3" style="padding:12px; text-align:center; color:#64748b;">لا توجد حركات مسجلة في هذه الفترة</td></tr>'}</tbody>
        </table>
        <div style="background:#f8fafc; border:1px solid #cbd5e1; padding:10px; border-radius:8px; margin-top:10px; font-size:12px; line-height:1.8;">
          <div style="display:flex; justify-content:space-between;">
            <span>إجمالي ديون الزبائن (لك):</span>
            <strong style="color:#be123c;">${custTotal} ${db.currency}</strong>
          </div>
          <div style="display:flex; justify-content:space-between;">
            <span>إجمالي مستحقات التجار (عليك):</span>
            <strong style="color:#1d4ed8;">${suppTotal} ${db.currency}</strong>
          </div>
          <div style="display:flex; justify-content:space-between; border-top:1px dashed #94a3b8; margin-top:4px; padding-top:4px; font-size:13.5px;">
            <strong>الرصيد الصافي:</strong>
            <strong style="color:#0f172a;">${net} ${db.currency}</strong>
          </div>
        </div>
        <div style="text-align:center; font-size:10px; color:#94a3b8; margin-top:8px;">
          تاريخ الطباعة: ${new Date().toLocaleDateString("ar-EG")} • تطبيق دفتري
        </div>`;
    }

    function setStatementPreset(preset, el) {
      document.querySelectorAll("#modal-statement .chip").forEach(c => c.classList.remove("active"));
      if (el) el.classList.add("active");

      if (preset === "all") {
        document.getElementById("st-date-from").value = "";
        document.getElementById("st-date-to").value = "";
      } else {
        const today = new Date();
        const past = new Date();
        past.setDate(today.getDate() - Number(preset));
        document.getElementById("st-date-from").value = past.toISOString().split("T")[0];
        document.getElementById("st-date-to").value = today.toISOString().split("T")[0];
      }
      if (statementMode === "general") renderGeneralReportPaper();
      else renderStatementPaper();
    }

    function applyCustomDateRange() {
      document.querySelectorAll("#modal-statement .chip").forEach(c => c.classList.remove("active"));
      if (statementMode === "general") renderGeneralReportPaper();
      else renderStatementPaper();
    }

    function getFilteredStatementTxs() {
      let txs = db.transactions.filter(t => t.personId === activePersonId);
      const fromDate = document.getElementById("st-date-from").value;
      const toDate = document.getElementById("st-date-to").value;

      if (fromDate) txs = txs.filter(t => t.date >= fromDate);
      if (toDate) txs = txs.filter(t => t.date <= toDate);
      return txs;
    }

    function renderStatementPaper() {
      const p = db.people.find(x => x.id === activePersonId);
      if (!p) return;
      const st = getPersonStats(activePersonId);
      const txs = getFilteredStatementTxs();
      const fromDate = document.getElementById("st-date-from").value;
      const toDate = document.getElementById("st-date-to").value;

      let periodLabel = "كشف شامل لجميع الحركات";
      if (fromDate && toDate) periodLabel = `من تاريخ: ${fromDate} إلى تاريخ: ${toDate}`;
      else if (fromDate) periodLabel = `من تاريخ: ${fromDate} حتى اليوم`;
      else if (toDate) periodLabel = `حتى تاريخ: ${toDate}`;

      let periodDebt = 0, periodPaid = 0;
      txs.forEach(t => {
        if (t.type === "debt") periodDebt += Number(t.amount);
        else periodPaid += Number(t.amount);
      });

      const rows = txs.map((t, index) => `
        <tr style="border-bottom:1px solid #e2e8f0; background:${index % 2 === 0 ? '#ffffff' : '#f8fafc'};">
          <td style="padding:6px 4px;">${t.date}</td>
          <td style="padding:6px 4px;">${t.type === 'debt' ? (p.type === 'customer' ? 'دين' : 'بضاعة') : (t.type === 'return' ? 'مرتجع' : 'دفعة')} ${t.note ? '(' + t.note + ')' : ''}</td>
          <td style="padding:6px 4px; font-weight:bold; color:${t.type === 'debt' ? '#be123c' : '#047857'};">${t.type === 'debt' ? '+' : '-'}${t.amount} ${db.currency}</td>
        </tr>`).join("");

      document.getElementById("printable-statement").innerHTML = `
        <div style="text-align:center; border-bottom:2px solid #0B876B; padding-bottom:8px; margin-bottom:10px;">
          ${db.logo ? `<img src="${db.logo}" style="max-height:50px; margin-bottom:4px;"/><br>` : ''}
          <h3 style="margin:0; color:#0B876B; font-size:17px;">${db.shopName}</h3>
          <div style="font-size:12px; font-weight:bold; margin-top:2px;">كشف حساب تفصيلي</div>
          <div style="font-size:11px; color:#475569; margin-top:2px;">${periodLabel}</div>
        </div>
        <div style="display:flex; justify-content:space-between; font-size:12px; margin-bottom:8px; background:#f1f5f9; padding:7px 10px; border-radius:6px;">
          <span><strong>الطرف:</strong> ${p.name}</span>
          <span><strong>الجوال:</strong> ${p.phone || '-'}</span>
        </div>
        <table style="width:100%; border-collapse:collapse; margin:8px 0; text-align:right; font-size:12px;">
          <thead>
            <tr style="background:#0B876B; color:#fff;">
              <th style="padding:6px 4px;">التاريخ</th>
              <th style="padding:6px 4px;">البيان</th>
              <th style="padding:6px 4px;">المبلغ</th>
            </tr>
          </thead>
          <tbody>${rows || '<tr><td colspan="3" style="padding:12px; text-align:center; color:#64748b;">لا توجد حركات مسجلة في هذه الفترة</td></tr>'}</tbody>
        </table>
        <div style="background:#f8fafc; border:1px solid #cbd5e1; padding:10px; border-radius:8px; margin-top:10px; font-size:12px; line-height:1.8;">
          <div style="display:flex; justify-content:space-between;">
            <span>مجموع الديون خلال الفترة:</span>
            <strong style="color:#be123c;">${periodDebt} ${db.currency}</strong>
          </div>
          <div style="display:flex; justify-content:space-between;">
            <span>مجموع الدفعات خلال الفترة:</span>
            <strong style="color:#047857;">${periodPaid} ${db.currency}</strong>
          </div>
          <div style="display:flex; justify-content:space-between; border-top:1px dashed #94a3b8; margin-top:4px; padding-top:4px; font-size:13.5px;">
            <strong>الرصيد الإجمالي المتبقي:</strong>
            <strong style="color:#0f172a;">${st.balance} ${db.currency}</strong>
          </div>
        </div>
        <div style="text-align:center; font-size:10px; color:#94a3b8; margin-top:8px;">
          تاريخ الطباعة: ${new Date().toLocaleDateString("ar-EG")} • تطبيق دفتري
        </div>`;
    }

    function printStatement() {
      if (window.AndroidApp && window.AndroidApp.printPage) {
        window.AndroidApp.printPage();
      } else {
        window.print();
      }
    }

    function generatePhotoCard() {
      const p = db.people.find(x => x.id === activePersonId);
      if (!p) return;
      const st = getPersonStats(activePersonId);
      const txs = db.transactions.filter(t => t.personId === activePersonId).slice(-6).reverse();
      const canvas = document.getElementById("card-canvas");
      const ctx = canvas.getContext("2d");
      canvas.width = 600;
      canvas.height = 360 + txs.length * 40;

      ctx.fillStyle = "#FFFFFF";
      ctx.fillRect(0, 0, canvas.width, canvas.height);

      ctx.fillStyle = "#0B876B";
      ctx.fillRect(0, 0, canvas.width, 95);
      ctx.fillStyle = "#FFFFFF";
      ctx.font = "bold 26px Tahoma";
      ctx.textAlign = "center";
      ctx.fillText(db.shopName, 300, 42);
      ctx.font = "16px Tahoma";
      ctx.fillText("كشف حساب رسمي - " + p.name, 300, 74);

      ctx.fillStyle = "#F1F5F9";
      ctx.fillRect(25, 115, 550, 70);
      ctx.fillStyle = "#0F172A";
      ctx.font = "bold 22px Tahoma";
      ctx.fillText(`الرصيد المتبقي: ${st.balance} ${db.currency}`, 300, 158);

      ctx.textAlign = "right";
      ctx.font = "bold 14px Tahoma";
      ctx.fillStyle = "#64748B";
      ctx.fillText("آخر الحركات المسجلة:", 565, 212);

      txs.forEach((t, i) => {
        const y = 248 + i * 38;
        ctx.fillStyle = t.type === "debt" ? "#E11D48" : "#0B876B";
        ctx.font = "bold 15px Tahoma";
        const label = `${t.type === "debt" ? "+" : "-"}${t.amount} ${db.currency}  (${t.note || "حركة"})`;
        ctx.fillText(label, 565, y);
        ctx.fillStyle = "#94A3B8";
        ctx.textAlign = "left";
        ctx.fillText(t.date, 35, y);
        ctx.textAlign = "right";
      });

      ctx.fillStyle = "#64748B";
      ctx.font = "12px Tahoma";
      ctx.textAlign = "center";
      ctx.fillText(`تاريخ الإصدار: ${new Date().toLocaleDateString("ar-EG")} • تطبيق دفتري`, 300, canvas.height - 20);

      lastCardDataUrl = canvas.toDataURL("image/png");
      document.getElementById("photo-card-preview").src = lastCardDataUrl;
      document.getElementById("modal-photo-card").classList.remove("hidden");
    }

    async function sharePhotoCard() {
      try {
        const res = await fetch(lastCardDataUrl);
        const blob = await res.blob();
        const file = new File([blob], `kashf_${Date.now()}.png`, { type: "image/png" });
        if (navigator.canShare && navigator.canShare({ files: [file] })) {
          await navigator.share({ files: [file], title: "كشف حساب" });
          return;
        }
      } catch (e) {}
      savePhotoCard();
    }

    function savePhotoCard() {
      const fileName = `kashf_${Date.now()}.png`;
      if (window.AndroidApp && window.AndroidApp.saveFile) {
        window.AndroidApp.saveFile(lastCardDataUrl, fileName);
      } else {
        const a = document.createElement("a");
        a.href = lastCardDataUrl;
        a.download = fileName;
        a.click();
      }
    }

    function sendWhatsAppReminder() {
      const p = db.people.find(x => x.id === activePersonId);
      const st = getPersonStats(activePersonId);
      if (!p.phone) return showToast("⚠️ يرجى إضافة رقم جوال أولاً");
      const cleanPhone = p.phone.replace(/^0/, "970").replace(/\D/g, "");
      const msg = `مرحباً ${p.name}، تحية طيبة من ${db.shopName}.\nنود تذكيركم بأن الرصيد المستحق في حسابكم هو: *${st.balance} ${db.currency}*.\nشكراً لتعاونكم.`;
      window.open(`https://wa.me/${cleanPhone}?text=${encodeURIComponent(msg)}`, "_blank");
    }

    function sendWhatsAppStatement() {
      const p = db.people.find(x => x.id === activePersonId);
      const st = getPersonStats(activePersonId);
      const txs = getFilteredStatementTxs();
      const fromDate = document.getElementById("st-date-from").value;
      const toDate = document.getElementById("st-date-to").value;
      if (!p.phone) return showToast("⚠️ يرجى إضافة رقم جوال أولاً");

      let periodTxt = "";
      if (fromDate && toDate) periodTxt = `\nالفترة: من ${fromDate} إلى ${toDate}`;
      else if (fromDate) periodTxt = `\nالفترة: من ${fromDate} حتى اليوم`;
      else if (toDate) periodTxt = `\nالفترة: حتى ${toDate}`;

      const cleanPhone = p.phone.replace(/^0/, "970").replace(/\D/g, "");
      const lines = txs.map(t => `• ${t.date}: ${t.type === 'debt' ? '+' : '-'}${t.amount} ${db.currency} (${t.note || '-'})`).join("\n");
      const msg = `*كشف حساب - ${db.shopName}*\nالاسم: ${p.name}${periodTxt}\n\nالحركات:\n${lines || 'لا توجد حركات في هذه الفترة'}\n\n*الرصيد المتبقي: ${st.balance} ${db.currency}*`;
      window.open(`https://wa.me/${cleanPhone}?text=${encodeURIComponent(msg)}`, "_blank");
    }

    function sendSMSReminder() {
      const p = db.people.find(x => x.id === activePersonId);
      const st = getPersonStats(activePersonId);
      if (!p.phone) return showToast("⚠️ يرجى إضافة رقم جوال أولاً");
      const msg = `مرحباً ${p.name}، الرصيد المستحق لديكم لدى ${db.shopName} هو ${st.balance} ${db.currency}.`;
      window.open(`sms:${p.phone}?body=${encodeURIComponent(msg)}`, "_self");
    }

    function renderAllTransactions() {
      const recent = [...db.transactions].reverse().slice(0, 15);
      document.getElementById("all-transactions-list").innerHTML = recent.map(t => {
        const p = db.people.find(x => x.id === t.personId);
        return `
          <div class="person-row">
            <div class="person-meta"><h4>${p ? p.name : 'طرف محذوف'} ${t.note ? '• ' + t.note : ''}</h4><span>${t.date}</span></div>
            <div class="person-bal ${t.type === 'debt' ? 'bal-debt' : 'bal-zero'}">${t.type === 'debt' ? '+' : '-'}${t.amount} ${db.currency}</div>
          </div>`;
      }).join("") || `<p class="hint-text">لا توجد حركات بعد</p>`;
    }

    function updateSettings() {
      db.shopName = document.getElementById("set-shop-name").value.trim() || "دفتري";
      db.currency = document.getElementById("set-currency").value;
      saveDB();
      showToast("تم حفظ الإعدادات ✓");
    }

    function uploadShopLogo(e) {
      const file = e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = (ev) => {
        const img = new Image();
        img.onload = () => {
          const c = document.createElement("canvas");
          const maxW = 240;
          const scale = Math.min(1, maxW / img.width);
          c.width = img.width * scale;
          c.height = img.height * scale;
          c.getContext("2d").drawImage(img, 0, 0, c.width, c.height);
          db.logo = c.toDataURL("image/png");
          saveDB();
          showToast("تم حفظ شعار المحل ✓");
        };
        img.src = ev.target.result;
      };
      reader.readAsDataURL(file);
    }

    function removeShopLogo() {
      db.logo = "";
      document.getElementById("logo-file-input").value = "";
      saveDB();
      showToast("تم حذف شعار المحل");
    }

    async function backupToGoogleDrive() {
      const jsonStr = JSON.stringify(db, null, 2);
      const fileName = `Daftari_Drive_Backup_${new Date().toISOString().split("T")[0]}.json`;

      if (window.AndroidApp && window.AndroidApp.shareBackupFile) {
        const b64 = btoa(unescape(encodeURIComponent(jsonStr)));
        window.AndroidApp.shareBackupFile(b64, fileName);
        return;
      }

      const file = new File([jsonStr], fileName, { type: "application/json" });
      if (navigator.canShare && navigator.canShare({ files: [file] })) {
        try {
          await navigator.share({
            files: [file],
            title: "نسخة احتياطية - تطبيق دفتري",
            text: "احفظ هذا الملف في Google Drive"
          });
          showToast("اختر Google Drive لحفظ النسخة ☁️");
          return;
        } catch (err) {}
      }
      exportBackupJSON();
      showToast("تم حفظ الملف في التنزيلات، يمكنك رفعه إلى Drive");
    }

    function exportBackupJSON() {
      const jsonStr = JSON.stringify(db, null, 2);
      const fileName = `Daftari_Backup_${new Date().toISOString().split("T")[0]}.json`;
      if (window.AndroidApp && window.AndroidApp.saveFile) {
        const b64 = btoa(unescape(encodeURIComponent(jsonStr)));
        window.AndroidApp.saveFile(b64, fileName);
      } else {
        const blob = new Blob([jsonStr], { type: "application/json" });
        const a = document.createElement("a");
        a.href = URL.createObjectURL(blob);
        a.download = fileName;
        a.click();
      }
    }

    function triggerImportBackup() {
      if (window.AndroidApp && window.AndroidApp.openBackupPicker) {
        window.AndroidApp.openBackupPicker();
      } else {
        document.getElementById("web-backup-input").click();
      }
    }

    function receiveNativeBackup(base64Str) {
      try {
        const jsonStr = decodeURIComponent(escape(atob(base64Str)));
        const parsed = JSON.parse(jsonStr);
        if (parsed.people && parsed.transactions) {
          db = parsed;
          saveDB();
          showToast("تمت استعادة النسخة بنجاح! 🎉");
        } else {
          showToast("⚠️ الملف لا يحتوي على بيانات صالحة");
        }
      } catch (e) {
        showToast("⚠️ تعذر قراءة ملف النسخة الاحتياطية");
      }
    }

    function importBackupJSON(e) {
      const file = e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        try {
          const parsed = JSON.parse(reader.result);
          if (parsed.people && parsed.transactions) {
            db = parsed;
            saveDB();
            showToast("تمت استعادة النسخة بنجاح! 🎉");
          } else {
            showToast("⚠️ ملف غير صالح");
          }
        } catch {
          showToast("⚠️ ملف غير صالح");
        }
      };
      reader.readAsText(file);
    }

    function closeModals() { document.querySelectorAll(".modal-backdrop").forEach(m => m.classList.add("hidden")); }
  </script>
</body>
</html>
