export function createDeepLink(search) {
    const input = new URLSearchParams(search);
    if ([...input.keys()].some(k => !["kind", "id", "t"].includes(k))) return null;
    if (["kind", "id", "t"].some(k => input.getAll(k).length > 1)) return null;
    const kind = input.get("kind"), id = input.get("id"), time = input.get("t");
    if (!["song", "album", "artist", "playlist", "podcast", "room"].includes(kind) || !/^[A-Za-z0-9_-]{1,160}$/.test(id || "")) return null;
    if (kind === "room" && id.length > 64) return null;
    if (time !== null && (kind !== "song" || !/^\d{1,18}$/.test(time))) return null;
    const query = new URLSearchParams({kind, id});
    if (time !== null) query.set("t", time);
    return "masgel-music://open?" + query;
}
if (typeof document !== "undefined") {
    const destination = createDeepLink(location.search);
    const status = document.getElementById("status");
    const open = document.getElementById("open");
    if (destination) {
        status.textContent = "Mengalihkan ke aplikasi MasGel Music.";
        open.href = destination;
        open.hidden = false;
        // Browser/OS may require a user gesture or confirmation. The manual button remains available.
        try { location.href = destination; } catch (_) { /* The fallback button stays visible. */ }
    } else {
        status.textContent = "Link musik tidak valid.";
    }
}
