/* Courier Management System - client-side validation & UI helpers.
   NOTE: these checks only improve the user experience. The same rules are
   enforced again on the server (com.courier.util.Validator). */
(function () {
  'use strict';

  /* ---------- validation rules: each returns true or an error message ---------- */
  var RULES = {
    required: function (v) { return v.trim() !== '' || 'This field is required.'; },
    name:     function (v) { return /^[A-Za-z][A-Za-z .'-]{1,59}$/.test(v.trim()) || 'Use 2-60 letters (spaces, . \' - allowed).'; },
    username: function (v) { return /^[A-Za-z0-9_]{4,20}$/.test(v.trim()) || 'Use 4-20 letters, numbers or underscores.'; },
    email:    function (v) { return (v.length <= 100 && /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(v.trim())) || 'Enter a valid email, like name@example.com.'; },
    phone:    function (v) { return /^[6-9][0-9]{9}$/.test(v.trim()) || 'Enter a 10-digit mobile number starting with 6-9.'; },
    pincode:  function (v) { return /^[1-9][0-9]{5}$/.test(v.trim()) || 'Enter a 6-digit PIN code.'; },
    city:     function (v) { return /^[A-Za-z][A-Za-z .'-]{1,39}$/.test(v.trim()) || 'Enter a valid city name.'; },
    address:  function (v) { var n = v.trim().length; return (n >= 5 && n <= 200) || 'Enter an address of 5-200 characters.'; },
    password: function (v) { return strength(v).ok || 'Use 8+ characters with upper and lower case letters, a number and a symbol.'; },
    weight:   function (v) { var n = parseFloat(v); return (/^\d+(\.\d{1,2})?$/.test(v.trim()) && n >= 0.1 && n <= 50) || 'Enter a weight from 0.1 to 50 kg (max 2 decimals).'; },
    tracking: function (v) { return /^CMS[0-9]{10}$/.test(v.trim().toUpperCase()) || 'Tracking numbers look like CMS followed by 10 digits.'; },
    min:      function (v, a) { return v.trim().length >= +a || 'Enter at least ' + a + ' characters.'; },
    max:      function (v, a) { return v.trim().length <= +a || 'Keep this under ' + a + ' characters.'; },
    match:    function (v, a, el) { var o = document.querySelector(a); return (o && v === o.value) || 'The values do not match.'; }
  };

  function strength(v) {
    var checks = [v.length >= 8, /[a-z]/.test(v), /[A-Z]/.test(v), /\d/.test(v), /[^A-Za-z0-9]/.test(v)];
    var score = checks.filter(Boolean).length;
    return { score: score, ok: checks.every(Boolean) && v.length <= 64 };
  }

  function check(el) {
    var rules = (el.getAttribute('data-rules') || '').split(/\s+/).filter(Boolean);
    var value = el.value, required = rules.indexOf('required') !== -1;
    if (!required && value.trim() === '') return true;          // optional + empty = fine
    for (var i = 0; i < rules.length; i++) {
      var parts = rules[i].split(':'), fn = RULES[parts[0]];
      if (!fn) continue;
      var res = fn(value, parts[1], el);
      if (res !== true) return res;
    }
    return true;
  }

  function show(el, msg) {
    var field = el.closest('.field'); if (!field) return;
    var out = field.querySelector('.field-error');
    field.classList.toggle('has-error', msg !== true);
    if (out) out.textContent = msg === true ? '' : msg;
    el.setAttribute('aria-invalid', msg === true ? 'false' : 'true');
  }

  function validateField(el) { var r = check(el); show(el, r); return r === true; }

  document.querySelectorAll('form[data-validate]').forEach(function (form) {
    form.setAttribute('novalidate', '');
    var fields = form.querySelectorAll('[data-rules]');

    fields.forEach(function (el) {
      el.addEventListener('blur', function () { if (el.value !== '' || el.getAttribute('data-touched')) validateField(el); el.setAttribute('data-touched', '1'); });
      el.addEventListener('input', function () { if (el.closest('.field').classList.contains('has-error')) validateField(el); });
    });

    // when a password changes, re-check any field that must match it
    fields.forEach(function (el) {
      var m = /(?:^|\s)match:(#\S+)/.exec(el.getAttribute('data-rules') || '');
      var src = m && form.querySelector(m[1]);
      if (src) src.addEventListener('input', function () { if (el.value) validateField(el); });
    });

    form.addEventListener('submit', function (e) {
      var first = null;
      fields.forEach(function (el) { if (!validateField(el) && !first) first = el; });
      if (first) { e.preventDefault(); first.focus(); return; }
      var btn = form.querySelector('button[type=submit]');
      if (btn) setTimeout(function () { btn.disabled = true; btn.textContent = 'Please wait...'; }, 0);
    });
  });

  /* ---------- password: show/hide + strength meter ---------- */
  document.querySelectorAll('input[type=password]').forEach(function (input) {
    var wrap = document.createElement('div'); wrap.className = 'pw-wrap';
    input.parentNode.insertBefore(wrap, input); wrap.appendChild(input);
    var tgl = document.createElement('button');
    tgl.type = 'button'; tgl.className = 'pw-toggle'; tgl.textContent = 'Show';
    tgl.setAttribute('aria-label', 'Show or hide password');
    tgl.addEventListener('click', function () {
      var hidden = input.type === 'password';
      input.type = hidden ? 'text' : 'password'; tgl.textContent = hidden ? 'Hide' : 'Show';
    });
    wrap.appendChild(tgl);

    if (input.hasAttribute('data-strength')) {
      var meter = document.createElement('div'); meter.className = 'meter'; meter.innerHTML = '<i></i>';
      var txt = document.createElement('div'); txt.className = 'meter-text';
      wrap.parentNode.insertBefore(meter, wrap.nextSibling); meter.parentNode.insertBefore(txt, meter.nextSibling);
      var labels = ['', 'Very weak', 'Weak', 'Fair', 'Good', 'Strong'];
      var colours = ['#d9263a', '#d9263a', '#e0701a', '#c9a800', '#5aa52e', '#14804a'];
      input.addEventListener('input', function () {
        var s = strength(input.value).score, bar = meter.firstChild;
        bar.style.width = (input.value ? s * 20 : 0) + '%'; bar.style.background = colours[s];
        txt.textContent = input.value ? labels[s] : '';
      });
    }
  });

  /* ---------- live price estimate (server recalculates the real price) ---------- */
  var est = document.getElementById('estimate');
  if (est) {
    var w = document.getElementById('weight'), s = document.getElementById('serviceType'), p = document.getElementById('packageType');
    var PRICE = { STANDARD: [40, 20], EXPRESS: [90, 35], OVERNIGHT: [160, 60] };
    var update = function () {
      var kg = parseFloat(w.value), r = PRICE[s.value];
      if (!r || isNaN(kg) || kg < 0.1 || kg > 50) { est.textContent = '--'; return; }
      var total = r[0] + r[1] * kg + (p.value === 'FRAGILE' ? 30 : 0);
      est.textContent = '\u20B9' + total.toFixed(2);
    };
    [w, s, p].forEach(function (el) { el.addEventListener('input', update); el.addEventListener('change', update); });
    update();
  }

  /* ---------- small helpers ---------- */
  document.querySelectorAll('input[data-upper]').forEach(function (el) {
    el.addEventListener('input', function () { el.value = el.value.toUpperCase().replace(/\s+/g, ''); });
  });
  document.querySelectorAll('form[data-confirm]').forEach(function (f) {
    f.addEventListener('submit', function (e) { if (!window.confirm(f.getAttribute('data-confirm'))) e.preventDefault(); });
  });
  document.querySelectorAll('.flash').forEach(function (f) {
    f.addEventListener('click', function () { f.remove(); });
    setTimeout(function () { if (f.parentNode) f.remove(); }, 9000);
  });
  var toggle = document.getElementById('navToggle'), header = document.getElementById('siteHeader');
  if (toggle) toggle.addEventListener('click', function () {
    var open = header.classList.toggle('nav-open'); toggle.setAttribute('aria-expanded', open);
  });
})();
