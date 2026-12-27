/** Applies "larger text" and "reduce motion". Load it in the <head> of every page. */
window.applyPrefs = () => {
    let prefs = {};
    try { prefs = JSON.parse(localStorage.getItem('smartcars.prefs')) || {}; } catch { /* defaults */ }
    document.documentElement.style.fontSize = prefs.largeText ? '112.5%' : '';

    let style = document.getElementById('reduce-motion');
    if (!style) {
        style = document.createElement('style');
        style.id = 'reduce-motion';
        document.head.append(style);
    }
    style.textContent = prefs.reduceMotion
        ? '*, *::before, *::after { animation: none !important; transition: none !important; scroll-behavior: auto !important; }'
        : '';
};
window.applyPrefs();
