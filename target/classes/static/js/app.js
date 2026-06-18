/**
 * Parenting Tracker — Shared UI Library
 * Zero dependencies, vanilla JS, modal + toast + CRUD helpers
 */
var App = (function() {
  'use strict';

  // ==================== Toast ====================
  var toastId = 0;
  function toast(msg, type) {
    type = type || 'success';
    var container = document.querySelector('.toast-container');
    if (!container) {
      container = document.createElement('div');
      container.className = 'toast-container';
      document.body.appendChild(container);
    }
    var el = document.createElement('div');
    el.className = 'toast toast-' + type;
    el.textContent = msg;
    container.appendChild(el);
    setTimeout(function() { el.remove(); }, 3000);
  }

  // ==================== Modal ====================
  var currentModal = null;

  function openModal(html) {
    closeModal();
    var overlay = document.createElement('div');
    overlay.className = 'modal-overlay';
    overlay.innerHTML = '<div class="modal">' + html + '</div>';
    document.body.appendChild(overlay);
    // Click overlay to close
    overlay.addEventListener('click', function(e) {
      if (e.target === overlay) closeModal();
    });
    // Close button
    var closeBtn = overlay.querySelector('.modal-close');
    if (closeBtn) closeBtn.addEventListener('click', closeModal);
    // Show
    requestAnimationFrame(function() { overlay.classList.add('show'); });
    currentModal = overlay;
    return overlay;
  }

  function closeModal() {
    if (currentModal) {
      currentModal.classList.remove('show');
      setTimeout(function() {
        if (currentModal) { currentModal.remove(); currentModal = null; }
      }, 250);
    }
  }

  // ==================== Fetch wrapper ====================
  function api(url, options) {
    options = options || {};
    return fetch(url, {
      method: options.method || 'GET',
      headers: Object.assign({ 'Content-Type': 'application/json' }, options.headers || {}),
      body: options.body ? JSON.stringify(options.body) : undefined
    }).then(function(r) {
      if (!r.ok) throw new Error('Request failed: ' + r.status);
      return r.json().catch(function() { return {}; });
    });
  }

  // ==================== Form builder ====================
  function createForm(fields) {
    var html = '';
    fields.forEach(function(f) {
      html += '<div class="form-group">';
      html += '<label class="form-label">' + f.label + (f.required ? ' <span style="color:var(--pink)">*</span>' : '') + '</label>';
      if (f.type === 'select') {
        html += '<select class="form-select" name="' + f.name + '"' + (f.required ? ' required' : '') + '>';
        html += '<option value="">请选择...</option>';
        (f.options || []).forEach(function(o) {
          html += '<option value="' + o.value + '"' + (o.value === f.value ? ' selected' : '') + '>' + o.label + '</option>';
        });
        html += '</select>';
      } else if (f.type === 'textarea') {
        html += '<textarea class="form-textarea" name="' + f.name + '" placeholder="' + (f.placeholder || '') + '"' + (f.required ? ' required' : '') + '>' + (f.value || '') + '</textarea>';
      } else if (f.type === 'datetime') {
        html += '<input class="form-input" type="datetime-local" name="' + f.name + '" value="' + (f.value || '') + '"' + (f.required ? ' required' : '') + '>';
      } else if (f.type === 'date') {
        html += '<input class="form-input" type="date" name="' + f.name + '" value="' + (f.value || '') + '"' + (f.required ? ' required' : '') + '>';
      } else if (f.type === 'number') {
        html += '<input class="form-input" type="number" name="' + f.name + '" value="' + (f.value || '') + '" placeholder="' + (f.placeholder || '') + '" step="' + (f.step || '1') + '"' + (f.required ? ' required' : '') + '>';
      } else if (f.type === 'stars') {
        html += '<div class="star-rating" data-name="' + f.name + '" data-value="' + (f.value || '3') + '">';
        for (var i=1;i<=5;i++) html += '<span class="sr-star' + (i<=(f.value||3) ? ' active' : '') + '" data-v="'+i+'">★</span>';
        html += '<input type="hidden" name="' + f.name + '" value="' + (f.value || '3') + '"></div>';
      } else if (f.type === 'faces') {
        var faces = ['😢','😕','😐','😊','😍'];
        html += '<div class="face-rating" data-name="' + f.name + '" data-value="' + (f.value || '3') + '">';
        for (var i=0;i<5;i++) html += '<span class="fr-face' + (i<=(f.value||3)-1 ? ' active' : '') + '" data-v="'+(i+1)+'">'+faces[i]+'</span>';
        html += '<input type="hidden" name="' + f.name + '" value="' + (f.value || '3') + '"></div>';
      } else if (f.type === 'slider') {
        var sv = f.value || 50; var opts = [10,30,50,70,100];
        html += '<div class="sugar-slider" data-name="' + f.name + '">';
        opts.forEach(function(o){ html += '<span class="ss-dot' + (o<=sv ? ' active' : '') + '" data-v="'+o+'">'+o+'%</span>'; });
        html += '<input type="hidden" name="' + f.name + '" value="' + sv + '"></div>';
      } else if (f.type === 'foodsearch') {
        html += '<input class="form-input food-search" type="text" name="' + f.name + '" value="' + (f.value || '') + '" placeholder="搜索或输入食物..." autocomplete="off">';
        html += '<div class="food-dropdown" style="display:none;max-height:160px;overflow-y:auto;border:1px solid var(--border);border-radius:8px;margin-top:4px;background:#fff"></div>';
      } else if (f.type === 'shopsearch') {
        html += '<input class="form-input shop-search" type="text" name="' + f.name + '" value="' + (f.value || '') + '" placeholder="搜索或输入店铺名..." autocomplete="off">';
        html += '<div class="food-dropdown" style="display:none;max-height:160px;overflow-y:auto;border:1px solid var(--border);border-radius:8px;margin-top:4px;background:#fff"></div>';
      } else if (f.type === 'teasearch') {
        html += '<input class="form-input tea-search" type="text" name="' + f.name + '" value="' + (f.value || '') + '" placeholder="搜索或输入奶茶名..." autocomplete="off">';
        html += '<div class="food-dropdown" style="display:none;max-height:160px;overflow-y:auto;border:1px solid var(--border);border-radius:8px;margin-top:4px;background:#fff"></div>';
      } else {
        html += '<input class="form-input" type="text" name="' + f.name + '" value="' + (f.value || '') + '" placeholder="' + (f.placeholder || '') + '"' + (f.required ? ' required' : '') + '>';
      }
      html += '</div>';
    });
    return html;
  }

  function getFormData(formEl) {
    var data = {};
    formEl.querySelectorAll('[name]').forEach(function(el) {
      if (el.value !== '') data[el.name] = el.value;
    });
    return data;
  }

  // Tea shop presets
  var teaShopPresets = [
    '喜茶','奈雪的茶','茶颜悦色','蜜雪冰城','古茗','茶百道','CoCo都可','一点点',
    '沪上阿姨','书亦烧仙草','益禾堂','霸王茶姬','甜啦啦','快乐番薯','茶主张',
    '瑞幸咖啡','星巴克','Manner','M Stand','Tims天好咖啡','库迪咖啡',
    '乐乐茶','伏小桃','茶话弄','爷爷不泡茶','LINLEE手打柠檬茶','柠季',
    '阿嬷手作','茉莉奶白','煲珠公','茶救星球','7分甜','桂桂茶',
    '一只酸奶牛','丸摩堂','兵立王','陈多多','茶理宜世','英歌魂'
  ];
  var teaNamePresets = [
    '多肉葡萄','霸气草莓','芝芝莓莓','满杯红柚','杨枝甘露','多肉芒芒',
    '幽兰拿铁','声声乌龙','桂花弄','筝筝纸鸢','人间烟火','栀子生椰',
    '珍珠奶茶','波霸奶茶','椰果奶茶','红豆奶茶','布丁奶茶','仙草奶茶',
    '柠檬水','柠檬茶','鸭屎香柠檬茶','苦瓜柠檬茶','石榴柠檬茶',
    '冰鲜柠檬水','满杯百香果','棒打鲜橙','鲜橙多多','葡萄芋圆',
    '茉莉奶绿','白桃乌龙','四季春茶','铁观音奶茶','大红袍奶茶',
    '烧仙草','书亦烧仙草','招牌烧仙草','椰椰烧仙草',
    '生椰拿铁','厚乳拿铁','陨石拿铁','生酪拿铁','酱香拿铁',
    '芝士奶盖茶','海盐奶盖','抹茶奶盖','可可奶盖',
    '黑糖波波','黑糖珍珠鲜奶','奥利奥波波冰','芒果波波冰',
    '草莓奶昔','芒果奶昔','香蕉奶昔','蓝莓奶昔',
    '手捣柠檬茶','原谅绿柠檬茶','泰绿柠檬茶','香水柠檬茶',
    '桂花酒酿奶茶','酒酿小圆子','桂花酒酿冰奶','米酿奶茶'
  ];
  // Food presets
  var foodPresets = [
    '米饭','面条','馒头','饺子','馄饨','包子','粽子','元宵','面包','蛋糕','饼干','披萨',
    '番茄炒蛋','蛋炒饭','宫保鸡丁','鱼香肉丝','糖醋排骨','红烧肉','麻婆豆腐','回锅肉','水煮鱼','酸菜鱼','烤鱼',
    '清蒸鱼','红烧鱼','清炒时蔬','炒西兰花','炒青菜','凉拌黄瓜','土豆丝','茄子煲','干煸豆角','蒜蓉生菜',
    '鸡蛋羹','煎蛋','煮鸡蛋','荷包蛋','鸡蛋饼','蛋花汤','紫菜蛋花汤',
    '排骨汤','鸡汤','鱼汤','番茄汤','玉米排骨汤','冬瓜汤','酸辣汤','豆腐汤',
    '牛肉面','炸酱面','热干面','担担面','兰州拉面','葱油拌面','炒面','意面',
    '炸鸡','薯条','汉堡','鸡翅','鸡腿','烤鸡','烤鸭','红烧鸭',
    '火锅','麻辣烫','烧烤','烤肉','涮羊肉','串串香','关东煮',
    '寿司','刺身','天妇罗','拉面','韩式烤肉','石锅拌饭','泰式咖喱','越南河粉',
    '白粥','小米粥','八宝粥','燕麦粥','南瓜粥','皮蛋瘦肉粥',
    '水果沙拉','蔬菜沙拉','三明治','饭团','手抓饼','煎饼果子',
    '奶茶','果汁','豆浆','牛奶','酸奶','可乐','雪碧','咖啡',
    '虾仁','螃蟹','扇贝','鱿鱼','带鱼','三文鱼','金枪鱼',
    '牛腩','牛排','羊肉串','羊排','猪蹄','红烧猪蹄','腊肉','香肠','培根',
    '豆腐','豆皮','腐竹','豆芽','海带','木耳','蘑菇','金针菇','香菇',
    '玉米','红薯','南瓜','芋头','山药','莲藕','胡萝卜','白萝卜','西红柿','洋葱','青椒'
  ];

  // ===== Custom field initializers =====
  function initCustomFields(container) {
    // Star rating
    container.querySelectorAll('.star-rating,.face-rating').forEach(function(sr){
      sr.querySelectorAll('.sr-star,.fr-face').forEach(function(star){
        star.addEventListener('click', function(){
          var v = parseInt(this.dataset.v);
          sr.dataset.value = v;
          sr.querySelector('input').value = v;
          sr.querySelectorAll('.sr-star,.fr-face').forEach(function(s,i){ s.classList.toggle('active', i<v) });
        });
      });
    });
    // Sugar slider
    container.querySelectorAll('.sugar-slider').forEach(function(ss){
      ss.querySelectorAll('.ss-dot').forEach(function(dot){
        dot.addEventListener('click', function(){
          var v = parseInt(this.dataset.v);
          ss.querySelector('input').value = v;
          ss.querySelectorAll('.ss-dot').forEach(function(d){ d.classList.toggle('active', parseInt(d.dataset.v)<=v) });
        });
      });
    });
    // Food search
    container.querySelectorAll('.food-search').forEach(function(fs){
      var dd = fs.nextElementSibling;
      fs.addEventListener('input', function(){
        var q = fs.value.toLowerCase();
        var matches = foodPresets.filter(function(f){ return f.toLowerCase().indexOf(q)>-1 }).slice(0,8);
        if (q && matches.length) { dd.innerHTML = matches.map(function(m){ return '<div style="padding:6px 12px;cursor:pointer;font-size:.82rem" onmousedown="event.preventDefault();this.closest(\'.form-group\').querySelector(\'.food-search\').value=\''+m+'\';this.parentElement.style.display=\'none\'">'+m+'</div>' }).join(''); dd.style.display='block' }
        else { dd.style.display='none' }
      });
      fs.addEventListener('blur', function(){ setTimeout(function(){dd.style.display='none'},200) });
    });
    // Shop search
    container.querySelectorAll('.shop-search').forEach(function(fs){
      var dd = fs.nextElementSibling;
      fs.addEventListener('input', function(){
        var q = fs.value.toLowerCase();
        var matches = teaShopPresets.filter(function(f){ return f.toLowerCase().indexOf(q)>-1 }).slice(0,8);
        if (q && matches.length) { dd.innerHTML = matches.map(function(m){ return '<div style="padding:6px 12px;cursor:pointer;font-size:.82rem" onmousedown="event.preventDefault();this.closest(\'.form-group\').querySelector(\'.shop-search\').value=\''+m+'\';this.parentElement.style.display=\'none\'">'+m+'</div>' }).join(''); dd.style.display='block' }
        else { dd.style.display='none' }
      });
      fs.addEventListener('blur', function(){ setTimeout(function(){dd.style.display='none'},200) });
    });
    // Tea name search
    container.querySelectorAll('.tea-search').forEach(function(fs){
      var dd = fs.nextElementSibling;
      fs.addEventListener('input', function(){
        var q = fs.value.toLowerCase();
        var matches = teaNamePresets.filter(function(f){ return f.toLowerCase().indexOf(q)>-1 }).slice(0,8);
        if (q && matches.length) { dd.innerHTML = matches.map(function(m){ return '<div style="padding:6px 12px;cursor:pointer;font-size:.82rem" onmousedown="event.preventDefault();this.closest(\'.form-group\').querySelector(\'.tea-search\').value=\''+m+'\';this.parentElement.style.display=\'none\'">'+m+'</div>' }).join(''); dd.style.display='block' }
        else { dd.style.display='none' }
      });
      fs.addEventListener('blur', function(){ setTimeout(function(){dd.style.display='none'},200) });
    });
  }

  // ==================== Delete confirm ====================
  function confirmDelete(msg, onConfirm) {
    var overlay = openModal(
      '<div class="modal-header"><h3>⚠️ 确认删除</h3><button class="modal-close">&times;</button></div>' +
      '<div class="modal-body"><p style="color:var(--text-light)">' + (msg || '确定要删除这条记录吗？') + '</p></div>' +
      '<div class="modal-footer">' +
      '<button class="btn btn-outline cancel-btn">取消</button>' +
      '<button class="btn btn-danger confirm-btn">确认删除</button>' +
      '</div>'
    );
    overlay.querySelector('.cancel-btn').addEventListener('click', closeModal);
    overlay.querySelector('.confirm-btn').addEventListener('click', function() {
      closeModal();
      if (onConfirm) onConfirm();
    });
  }

  // ==================== Date helpers ====================
  // Convert "yyyy-MM-dd HH:mm:ss" → "yyyy-MM-ddTHH:mm" for datetime-local input
  function toFormDatetime(val) {
    if (!val) return '';
    val = String(val);
    if (val.indexOf('T') > -1) return val.substring(0, 16);
    if (val.length >= 16) return val.substring(0, 10) + 'T' + val.substring(11, 16);
    return val;
  }
  // Convert "yyyy-MM-dd" → keep as-is for date input
  function toFormDate(val) {
    if (!val) return '';
    val = String(val);
    return val.substring(0, 10);
  }

  var dateFields = ['startTime','endTime','mealTime','drinkTime','sleepTime','wakeTime','recordDate','milestoneDate'];

  function prepFieldValue(field, existing) {
    if (existing[field.name] === undefined && existing[field.name] !== null) return;
    var v = existing[field.name];
    if (v === null || v === undefined) return;
    if (field.type === 'datetime' && dateFields.indexOf(field.name) > -1) {
      field.value = toFormDatetime(v);
    } else if (field.type === 'date') {
      field.value = toFormDate(v);
    } else if (field.type === 'number') {
      field.value = v;
    } else {
      field.value = v;
    }
  }

  function convertFormData(data) {
    Object.keys(data).forEach(function(k) {
      if (dateFields.indexOf(k) > -1 && data[k] && data[k].indexOf('T') > -1) {
        data[k] = data[k].replace('T', ' ') + ':00';
      }
      if (['durationMinutes','price','sugarLevel','rating','appetiteLevel','interruptions','heightCm','weightKg','headCircumferenceCm'].indexOf(k) > -1) {
        data[k] = parseFloat(data[k]) || 0;
      }
      if (k === 'nap') data[k] = data[k] === 'true';
    });
    return data;
  }

  // ==================== Public API ====================
  return {
    toast: toast, openModal: openModal, closeModal: closeModal,
    api: api, createForm: createForm, getFormData: getFormData,
    confirmDelete: confirmDelete, toFormDatetime: toFormDatetime,
    initCustomFields: initCustomFields,

    openAddModal: function(title, fields, endpoint, onSaved) {
      var html = '<div class="modal-header"><h3>' + title + '</h3><button class="modal-close">&times;</button></div>';
      html += '<div class="modal-body"><form id="add-form">' + createForm(fields) + '</form></div>';
      html += '<div class="modal-footer"><button class="btn btn-outline cancel-btn">取消</button><button class="btn btn-primary save-btn">💾 保存</button></div>';
      var overlay = openModal(html);
      overlay.querySelector('.cancel-btn').addEventListener('click', closeModal);
      overlay.querySelector('.save-btn').addEventListener('click', function() {
        var form = overlay.querySelector('#add-form');
        if (!form.checkValidity()) { form.reportValidity(); return; }
        var data = getFormData(form);
        convertFormData(data);
        api(endpoint, { method: 'POST', body: data }).then(function(res) {
          toast('✅ 保存成功！'); closeModal(); if (onSaved) onSaved(res);
        }).catch(function(err) { toast('❌ 失败: ' + err.message, 'error'); });
      });
      initCustomFields(overlay);
    },

    openEditModal: function(title, fields, endpoint, existing, onSaved) {
      fields.forEach(function(f) { prepFieldValue(f, existing); });
      var html = '<div class="modal-header"><h3>' + title + '</h3><button class="modal-close">&times;</button></div>';
      html += '<div class="modal-body"><form id="edit-form">' + createForm(fields) + '</form></div>';
      html += '<div class="modal-footer"><button class="btn btn-outline cancel-btn">取消</button><button class="btn btn-primary save-btn">💾 更新</button></div>';
      var overlay = openModal(html);
      overlay.querySelector('.cancel-btn').addEventListener('click', closeModal);
      overlay.querySelector('.save-btn').addEventListener('click', function() {
        var form = overlay.querySelector('#edit-form');
        if (!form.checkValidity()) { form.reportValidity(); return; }
        var data = getFormData(form);
        convertFormData(data);
        api(endpoint, { method: 'PUT', body: data }).then(function(res) {
          toast('✅ 更新成功！'); closeModal(); if (onSaved) onSaved(res);
        }).catch(function(err) { toast('❌ 失败: ' + err.message, 'error'); });
      });
      initCustomFields(overlay);
    },

    openDetailModal: function(title, fields, data) {
      var faces = ['😢','😕','😐','😊','😍'];
      function fmtVal(fname, v) {
        if (v === null || v === undefined || v === '' || v === 0) return null;
        if (fname === 'appetiteLevel' || fname === 'rating') {
          var n = parseInt(v); if (isNaN(n) || n<1 || n>5) return v;
          var s = ''; for (var i=0;i<n;i++) s += faces[i];
          return '<span style="font-size:1.3rem">' + s + '</span>';
        }
        if (fname === 'sugarLevel') {
          var sv = parseInt(v); if (isNaN(sv)) return v;
          var dots = [10,30,50,70,100];
          var h = ''; dots.forEach(function(d){ h += '<span style="display:inline-block;padding:2px 8px;margin:0 2px;border-radius:10px;font-size:.72rem;font-weight:700;' + (d<=sv ? 'background:linear-gradient(135deg,var(--pink),var(--pink-dark));color:#fff' : 'background:#F5F1EB;color:var(--text-light)') + '">'+d+'%</span>' });
          return '<div style="display:flex;gap:2px">' + h + '</div>';
        }
        if (fname === 'durationMinutes') { var m = parseInt(v); if (isNaN(m)) return v; return Math.floor(m/60) + 'h ' + (m%60) + 'min' }
        if (fname === 'nap') return v ? '🌞 午睡' : '🌙 夜间睡眠';
        if (v === true) return '✅ 是'; if (v === false) return '❌ 否';
        return v;
      }
      var html = '<div class="modal-header"><h3>' + title + '</h3><button class="modal-close">&times;</button></div>';
      html += '<div class="modal-body"><div class="detail-list">';
      fields.forEach(function(f) {
        var raw = data[f.name];
        var v = fmtVal(f.name, raw);
        if (v === null) return;
        html += '<div class="detail-row"><div class="detail-label">' + f.label + '</div><div class="detail-value">' + v + '</div></div>';
      });
      html += '</div></div>';
      html += '<div class="modal-footer"><button class="btn btn-outline cancel-btn">关闭</button></div>';
      var overlay = openModal(html);
      overlay.querySelector('.cancel-btn').addEventListener('click', closeModal);
    }
  };
})();
// Hamburger menu auto-init
(function(){var nav=document.querySelector(".navbar .nav-links");if(!nav)return;var btn=document.createElement("button");btn.className="hamburger";btn.innerHTML="☰";nav.parentNode.insertBefore(btn,nav);btn.addEventListener("click",function(){nav.classList.toggle("open")});document.addEventListener("click",function(e){if(!nav.contains(e.target)&&e.target!==btn)nav.classList.remove("open")});nav.querySelectorAll("a").forEach(function(a){a.addEventListener("click",function(){nav.classList.remove("open")})})})();
// Mobile bottom nav auto-init
(function(){var items=[{icon:'📊',label:'总览',href:'/'},{icon:'🏃',label:'活动',href:'/activities'},{icon:'🍽️',label:'饮食',href:'/diets'},{icon:'😴',label:'睡眠',href:'/sleeps'},{icon:'🏆',label:'里程碑',href:'/milestones'}];var mn=document.createElement('div');mn.className='mobile-nav';mn.innerHTML='<div class="mn-inner">'+items.map(function(i){var active=location.pathname===i.href||(i.href!=='/'&&location.pathname.startsWith(i.href));return'<a href="'+i.href+'" class="mn-item'+(active?' active':'')+'"><span class="mn-icon">'+i.icon+'</span>'+i.label+'</a>'}).join('')+'</div>';document.body.appendChild(mn)})();
