(() => {
  const toggle = document.querySelector('.menu-toggle');
  const nav = document.getElementById('primary-nav');
  const compact = matchMedia('(max-width: 1024px)');
  const expanded = () => toggle.getAttribute('aria-expanded') === 'true';
  const close = () => toggle.setAttribute('aria-expanded', 'false');

  toggle.addEventListener('click', () => toggle.setAttribute('aria-expanded', String(!expanded())));
  document.addEventListener('click', event => {
    if (!toggle.contains(event.target) && (!nav.contains(event.target) || event.target.closest('a'))) close();
  });
  document.addEventListener('focusin', event => {
    if (!toggle.contains(event.target) && !nav.contains(event.target)) close();
  });
  document.addEventListener('keydown', event => {
    if (event.key === 'Escape' && expanded()) {
      close();
      toggle.focus();
    }
  });
  compact.addEventListener('change', () => {
    if (compact.matches && nav.contains(document.activeElement)) toggle.focus();
    else if (!compact.matches && document.activeElement === toggle) nav.querySelector('a').focus();
    close();
  });
})();
