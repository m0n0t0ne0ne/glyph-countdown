// Plays clips and scenes only while they are on screen; honours Reduce motion; drives the pickers.
(function () {
  var still = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  var PAUSE = '<svg class="i-pause" viewBox="0 0 14 14"><path d="M3 1v12M11 1v12" stroke="currentColor" stroke-width="2.4"/></svg>';
  var PLAY = '<svg class="i-play" viewBox="0 0 14 14"><path d="M3 1l10 6-10 6z" fill="currentColor"/></svg>';

  document.querySelectorAll('video').forEach(function (v) {
    v.muted = true; v.loop = true; v.playsInline = true;
    var fig = v.closest('.clip');
    if (fig && !fig.querySelector('.toggle')) {
      var b = document.createElement('button');
      b.className = 'toggle'; b.type = 'button'; b.setAttribute('aria-label', 'Pause clip');
      b.innerHTML = PAUSE + PLAY;
      b.addEventListener('click', function () {
        var paused = !fig.classList.contains('paused');
        fig.classList.toggle('paused', paused);
        fig.dataset.user = paused ? 'paused' : 'playing';
        b.setAttribute('aria-label', paused ? 'Play clip' : 'Pause clip');
        fig.querySelectorAll('video').forEach(function (x) { paused ? x.pause() : x.play().catch(function () {}); });
      });
      fig.appendChild(b);
      if (still) fig.classList.add('paused');
    }
  });

  var io = new IntersectionObserver(function (es) {
    es.forEach(function (e) {
      var el = e.target;
      if (el.tagName === 'VIDEO') {
        var fig = el.closest('.clip');
        var userPaused = fig && fig.dataset.user === 'paused';
        var wanted = e.isIntersecting && !userPaused && !(still && !(fig && fig.dataset.user === 'playing'));
        if (wanted) { if (!el.src && el.dataset.src) el.src = el.dataset.src; el.play().catch(function () {}); }
        else el.pause();
      } else {
        el.classList.toggle('off', !e.isIntersecting);
        el.querySelectorAll('video').forEach(function (x) {
          if (e.isIntersecting && !still) { if (!x.src && x.dataset.src) x.src = x.dataset.src; x.play().catch(function () {}); }
          else x.pause();
        });
      }
    });
  }, { threshold: 0.2 });
  document.querySelectorAll('video').forEach(function (v) { if (!v.closest('.scene')) io.observe(v); });
  document.querySelectorAll('.scene').forEach(function (s) { io.observe(s); });

  // pickers: buttons carry data-src, data-poster and data-note for one target video
  document.querySelectorAll('.picker').forEach(function (p) {
    var v = document.querySelector(p.dataset.target);
    var note = p.dataset.note ? document.querySelector(p.dataset.note) : null;
    var name = p.dataset.name ? document.querySelector(p.dataset.name) : null;
    p.addEventListener('click', function (e) {
      var b = e.target.closest('button'); if (!b) return;
      p.querySelectorAll('button').forEach(function (x) { x.setAttribute('aria-pressed', x === b ? 'true' : 'false'); });
      v.poster = b.dataset.poster; v.src = b.dataset.src;
      var fig = v.closest('.clip');
      if (!(fig && fig.dataset.user === 'paused') && !still) v.play().catch(function () {});
      if (note) note.textContent = b.dataset.note || '';
      if (name) name.textContent = b.textContent;
    });
  });
})();
