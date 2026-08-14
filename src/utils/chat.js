/**
 * Trigger Tawk.to live chat window on demand without keeping a floating bubble on screen.
 */
export function openLiveChat() {
  if (typeof window !== 'undefined' && window.Tawk_API && typeof window.Tawk_API.maximize === 'function') {
    if (typeof window.Tawk_API.showWidget === 'function') {
      window.Tawk_API.showWidget();
    }
    window.Tawk_API.maximize();
  } else {
    const contactSection = document.getElementById('contact');
    if (contactSection) {
      contactSection.scrollIntoView({ behavior: 'smooth' });
    } else {
      window.location.href = 'mailto:concierge@peaffee.com';
    }
  }
}
