"""Built-in network + cosmetic AdBlock for Astra Lite (enabled by default)."""
from urllib.parse import urlparse

BLOCKED_HOSTS = frozenset({
    # Google Ads & Analytics
    "doubleclick.net", "googleadservices.com", "googlesyndication.com",
    "adservice.google.com", "adservice.google.ru", "pagead2.googlesyndication.com",
    "tpc.googlesyndication.com", "google-analytics.com", "googletagmanager.com",
    "googletagservices.com", "ads.youtube.com", "ad.doubleclick.net",
    "stats.g.doubleclick.net", "cm.g.doubleclick.net", "imasdk.googleapis.com",
    "fundingchoicesmessages.google.com",
    # Yandex Direct / RTB / Metrika / AdFox
    "an.yandex.ru", "bs.yandex.ru", "yabs.yandex.ru", "yabs.yandex.com",
    "mc.yandex.ru", "mc.yandex.com", "yandexadexchange.net", "ads.adfox.ru",
    "banners.adfox.ru", "fenix.adfox.ru", "adfox.yandex.ru", "dsp.yandex.ru",
    "awaps.yandex.ru", "awaps.yandex.net",
    # VK / Mail.ru / MyTarget / Rambler / Runet
    "ad.mail.ru", "r.mail.ru", "top-fwz1.mail.ru", "target.my.com",
    "ad.adriver.ru", "content.adriver.ru", "adriver.ru", "begun.ru",
    "ssp.rambler.ru", "dsp.rambler.ru", "ad.rambler.ru", "counter.rambler.ru",
    "relap.io", "smi2.ru", "smi2.net", "lentainform.com", "marketgid.com",
    "mgid.com", "directadvert.ru", "redtram.com", "mediametrics.ru",
    "adskeeper.com", "adskeeper.co.uk", "trafmag.com", "teasernet.com",
    "rtbsystem.com", "hybrid.ai", "buzzoola.com", "nativeroll.tv",
    "pladform.ru", "rutarget.ru", "soloway.ru", "betweenx.com", "betweendigital.com",
    "otm-r.com", "weborama.fr", "weborama.ru", "tns-counter.ru", "liveinternet.ru",
    # Global Ad Networks, Popunders & Trackers
    "connect.facebook.net", "pixel.facebook.com", "an.facebook.com",
    "ads.twitter.com", "analytics.twitter.com", "ads-api.twitter.com",
    "analytics.tiktok.com", "ads.tiktok.com", "amazon-adsystem.com",
    "aax.amazon-adsystem.com", "adnxs.com", "ib.adnxs.com", "taboola.com",
    "cdn.taboola.com", "outbrain.com", "widgets.outbrain.com", "criteo.com",
    "criteo.net", "static.criteo.net", "pubmatic.com", "rubiconproject.com",
    "openx.net", "casalemedia.com", "indexww.com", "smartadserver.com",
    "sharethrough.com", "bidswitch.net", "lijit.com", "33across.com",
    "teads.tv", "revcontent.com", "zemanta.com", "media.net",
    "adroll.com", "adform.net", "adcolony.com", "applovin.com",
    "unityads.unity3d.com", "vungle.com", "chartboost.com", "inmobi.com",
    "propellerads.com", "popads.net", "popcash.net", "exoclick.com",
    "syndication.exoclick.com", "trafficjunky.net", "juicyads.com",
    "adsterra.com", "profitablegatecpm.com", "highperformanceformat.com",
    "scorecardresearch.com", "quantserve.com", "chartbeat.com", "chartbeat.net",
    "hotjar.com", "static.hotjar.com", "mixpanel.com", "amplitude.com",
    "segment.io", "segment.com", "sentry.io", "newrelic.com", "nr-data.net",
    "clarity.ms", "bat.bing.com", "ads.linkedin.com", "px.ads.linkedin.com",
    "ads.reddit.com", "events.redditmedia.com", "ads.pinterest.com",
    "ct.pinterest.com", "moatads.com", "doubleverify.com", "adsafeprotected.com",
    "serving-sys.com", "flashtalking.com", "yieldmo.com", "triplelift.com",
    "spotxchange.com", "spotx.tv", "springserve.com", "undertone.com",
    "gumgum.com", "kargo.com", "sovrn.com", "rhythmone.com", "sonobi.com",
})

BLOCKED_PATHS = (
    "/pagead/", "/adserver/", "/adservice/", "/ads/ga-audiences",
    "/doubleclick/", "/yandex_rtb", "/adfox/", "/popunder",
    "/vast.xml", "/vmap.xml", "/prebid.", "adsbygoogle.js",
    "/gpt/pubads_impl", "/banners/ad_", "/ad_banner",
)

COSMETIC_SCRIPT = r"""
(function() {
  if (location.protocol !== 'http:' && location.protocol !== 'https:') return;
  const css = `
    ins.adsbygoogle, .adsbygoogle, [id^="google_ads_iframe"], [id^="div-gpt-ad"], .google-auto-placed,
    [id^="yandex_rtb"], [class*="yandex_rtb"], .ya-direct, [data-bem*="direct"], .DirectBanner,
    [id^="adfox_"], [class*="adfox-banner"], .adfox_banner,
    [data-ad-block], .ads_ad_box, .ads_ads_box, .trg-b-banner-block, [id^="trg-b-"],
    [class*="ad-banner"], [class*="ad_banner"], [id*="ad-banner"], [id*="ad_banner"],
    [class*="ad-container"], [class*="ad-wrapper"], [class*="ad-slot"], [data-ad-slot], [data-ad-unit],
    [aria-label="Advertisement"], [aria-label="Реклама"], [data-testid="placementTracking"],
    .taboola-widget, [id^="taboola-"], .OUTBRAIN, [id^="outbrain_"], .mgbox, [id^="M"][id*="ScriptRoot"],
    iframe[src*="doubleclick.net"], iframe[src*="googlesyndication.com"], iframe[src*="an.yandex.ru"],
    iframe[src*="adfox"], iframe[src*="adnxs.com"], iframe[src*="criteo."], iframe[src*="taboola."],
    ytd-ad-slot-renderer, ytd-in-feed-ad-layout-renderer, ytd-banner-promo-renderer,
    ytd-promoted-sparkles-web-renderer, ytm-promoted-sparkles-web-renderer, ytm-promoted-video-renderer,
    ytm-companion-slot, #player-ads, #masthead-ad, .ytp-ad-overlay-container, .ytp-ad-text-overlay,
    tp-yt-paper-dialog:has(ytd-enforcement-message-view-model) {
      display: none !important;
      visibility: hidden !important;
      height: 0 !important;
      min-height: 0 !important;
      pointer-events: none !important;
    }
  `;
  const inject = () => {
    if (document.getElementById('astra-adblock-css')) return;
    const target = document.head || document.documentElement;
    if (!target) return;
    const el = document.createElement('style');
    el.id = 'astra-adblock-css';
    el.textContent = css;
    target.appendChild(el);
  };
  document.addEventListener('DOMContentLoaded', inject, { once: true });
  inject();
  if (location.hostname.includes('youtube.com') || location.hostname.includes('youtu.be')) {
    setInterval(() => {
      const player = document.querySelector('.ad-showing');
      if (player) {
        const v = player.querySelector('video');
        if (v && isFinite(v.duration) && v.duration > 0) {
          v.muted = true;
          v.currentTime = v.duration;
        }
      }
      const btn = document.querySelector('.ytp-skip-ad-button, .ytp-ad-skip-button, .ytp-ad-skip-button-modern');
      if (btn) btn.click();
    }, 350);
  }
})();
"""


def should_block(url: str) -> bool:
    if not url or not url.startswith(("http://", "https://")):
        return False
    parsed = urlparse(url)
    host = (parsed.hostname or "").lower()
    if not host:
        return False
    if host in BLOCKED_HOSTS:
        return True
    parts = host.split(".")
    for i in range(1, len(parts) - 1):
        if ".".join(parts[i:]) in BLOCKED_HOSTS:
            return True
    path = (parsed.path or "").lower()
    return any(tok in path for tok in BLOCKED_PATHS)


def install(profile):
    """Installs network URL interceptor + cosmetic script on a QWebEngineProfile."""
    from PySide6.QtWebEngineCore import QWebEngineScript, QWebEngineUrlRequestInfo, QWebEngineUrlRequestInterceptor

    class AstraAdBlockInterceptor(QWebEngineUrlRequestInterceptor):
        def __init__(self, parent=None):
            super().__init__(parent)
            self.blocked = 0

        def interceptRequest(self, info):
            if info.resourceType() == QWebEngineUrlRequestInfo.ResourceType.ResourceTypeMainFrame:
                return
            url = info.requestUrl().toString()
            if should_block(url):
                self.blocked += 1
                info.block(True)

    interceptor = AstraAdBlockInterceptor(profile)
    profile.setUrlRequestInterceptor(interceptor)

    script = QWebEngineScript()
    script.setName("Astra AdBlock")
    script.setWorldId(QWebEngineScript.ScriptWorldId.ApplicationWorld)
    script.setInjectionPoint(QWebEngineScript.InjectionPoint.DocumentCreation)
    script.setRunsOnSubFrames(True)
    script.setSourceCode(COSMETIC_SCRIPT)
    profile.scripts().insert(script)
    return interceptor
