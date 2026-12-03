/* ==========================================================
   Imagine Studio – behaviour for templates/image.html
   ========================================================== */
(function () {
    "use strict";

    const $ = (sel) => document.querySelector(sel);

    const frame        = $("#frame");
    const img          = $("#generatedImage");
    const form         = $("#promptForm");
    const input        = $("#promptInput");
    const field        = input ? input.closest(".field") : null;
    const charCount    = $("#charCount");
    const loader       = $("#loader");
    const loaderMsg    = $("#loaderMsg");
    const loaderTime   = $("#loaderTime");
    const lightbox     = $("#lightbox");
    const lightboxImg  = $("#lightboxImg");
    const toast        = $("#toast");

    const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    const finePointer  = window.matchMedia("(hover: hover) and (pointer: fine)").matches;

    /* ---------- Image reveal ---------- */

    function markLoaded() { frame.classList.add("is-loaded"); }

    if (img) {
        if (img.complete && img.naturalWidth) {
            // Let the entrance animation play first, then reveal
            setTimeout(markLoaded, 350);
        } else {
            img.addEventListener("load", markLoaded, { once: true });
            img.addEventListener("error", () => {
                frame.classList.add("is-empty");
                showToast("Could not load the generated image");
            }, { once: true });
        }
    } else if (frame) {
        frame.classList.add("is-empty");
    }

    /* ---------- 3D tilt + glare on the image ---------- */

    if (frame && img && finePointer && !reduceMotion) {
        const MAX_TILT = 6;

        frame.addEventListener("mousemove", (e) => {
            const r = frame.getBoundingClientRect();
            const x = (e.clientX - r.left) / r.width;
            const y = (e.clientY - r.top) / r.height;
            frame.style.transform =
                `perspective(1200px) rotateX(${(0.5 - y) * MAX_TILT}deg) rotateY(${(x - 0.5) * MAX_TILT}deg)`;
            frame.style.setProperty("--gx", `${x * 100}%`);
            frame.style.setProperty("--gy", `${y * 100}%`);
        });

        frame.addEventListener("mouseleave", () => {
            frame.style.transform = "";
        });
    }

    /* ---------- Lightbox ---------- */

    function openLightbox() {
        if (!img) return;
        lightboxImg.src = img.src;
        lightbox.classList.add("is-open");
        lightbox.setAttribute("aria-hidden", "false");
        document.body.classList.add("no-scroll");
        $("#lightboxClose").focus();
    }

    function closeLightbox() {
        lightbox.classList.remove("is-open");
        lightbox.setAttribute("aria-hidden", "true");
        document.body.classList.remove("no-scroll");
    }

    if (img) img.addEventListener("click", openLightbox);
    const fullscreenBtn = $("#fullscreenBtn");
    if (fullscreenBtn) fullscreenBtn.addEventListener("click", openLightbox);
    lightbox.addEventListener("click", closeLightbox);

    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape" && lightbox.classList.contains("is-open")) closeLightbox();
    });

    /* ---------- Download with a friendly file name ---------- */

    const downloadBtn = $("#downloadBtn");
    if (downloadBtn) {
        const promptEl = $("#promptText");
        if (promptEl) {
            const slug = promptEl.textContent.trim().toLowerCase()
                .replace(/[^a-z0-9]+/g, "-").replace(/^-+|-+$/g, "").slice(0, 40);
            if (slug) downloadBtn.setAttribute("download", `${slug}.png`);
        }
        downloadBtn.addEventListener("click", () => showToast("Download started"));
    }

    /* ---------- Copy prompt ---------- */

    const copyBtn = $("#copyPromptBtn");
    if (copyBtn) {
        copyBtn.addEventListener("click", async () => {
            const text = $("#promptText").textContent.trim();
            try {
                await navigator.clipboard.writeText(text);
            } catch (_) {
                // Fallback for non-secure contexts (e.g. plain http on a LAN IP)
                const ta = document.createElement("textarea");
                ta.value = text;
                document.body.appendChild(ta);
                ta.select();
                document.execCommand("copy");
                ta.remove();
            }
            copyBtn.classList.add("is-done");
            showToast("Prompt copied to clipboard");
            setTimeout(() => copyBtn.classList.remove("is-done"), 1500);
        });
    }

    /* ---------- Prompt input ---------- */

    function updateCount() {
        if (charCount) charCount.textContent = `${input.value.length} / ${input.maxLength}`;
    }

    if (input) {
        updateCount();
        input.addEventListener("input", () => {
            updateCount();
            field.classList.remove("is-invalid");
        });
        input.addEventListener("keydown", (e) => {
            if (e.key === "Enter" && (e.ctrlKey || e.metaKey)) {
                e.preventDefault();
                form.requestSubmit ? form.requestSubmit() : form.submit();
            }
        });
    }

    document.querySelectorAll(".chip--suggest").forEach((chip) => {
        chip.addEventListener("click", () => {
            input.value = chip.dataset.prompt;
            updateCount();
            field.classList.remove("is-invalid");
            input.focus();
        });
    });

    /* ---------- Submit → loading overlay ---------- */

    const messages = [
        "Reading your prompt…",
        "Sketching the composition…",
        "Mixing colours and light…",
        "Adding fine details…",
        "Polishing the final pixels…",
        "Almost there…"
    ];
    let msgTimer, clockTimer;

    function showLoader() {
        let i = 0, seconds = 0;
        loaderMsg.textContent = messages[0];
        loaderTime.textContent = "0";
        loader.classList.add("is-active");
        loader.setAttribute("aria-hidden", "false");

        msgTimer = setInterval(() => {
            i = Math.min(i + 1, messages.length - 1);
            loaderMsg.classList.add("is-changing");
            setTimeout(() => {
                loaderMsg.textContent = messages[i];
                loaderMsg.classList.remove("is-changing");
            }, 300);
        }, 4000);

        clockTimer = setInterval(() => {
            loaderTime.textContent = String(++seconds);
        }, 1000);
    }

    function hideLoader() {
        clearInterval(msgTimer);
        clearInterval(clockTimer);
        loader.classList.remove("is-active");
        loader.setAttribute("aria-hidden", "true");
    }

    if (form) {
        form.addEventListener("submit", (e) => {
            input.value = input.value.trim();
            if (!input.value) {
                e.preventDefault();
                field.classList.remove("is-invalid");
                void field.offsetWidth; // restart shake animation
                field.classList.add("is-invalid");
                input.focus();
                showToast("Please describe the image you want");
                return;
            }
            showLoader();
        });
    }

    const regenerateBtn = $("#regenerateBtn");
    if (regenerateBtn) {
        regenerateBtn.addEventListener("click", () => {
            const promptEl = $("#promptText");
            if (promptEl) input.value = promptEl.textContent.trim();
            form.requestSubmit ? form.requestSubmit() : (showLoader(), form.submit());
        });
    }

    // Hide the overlay if the user navigates back to this page from the cache
    window.addEventListener("pageshow", (e) => { if (e.persisted) hideLoader(); });

    /* ---------- Button ripple ---------- */

    document.querySelectorAll(".btn").forEach((btn) => {
        btn.addEventListener("pointerdown", (e) => {
            if (reduceMotion) return;
            const r = btn.getBoundingClientRect();
            const size = Math.max(r.width, r.height);
            const ripple = document.createElement("span");
            ripple.className = "ripple";
            ripple.style.width = ripple.style.height = `${size}px`;
            ripple.style.left = `${e.clientX - r.left - size / 2}px`;
            ripple.style.top = `${e.clientY - r.top - size / 2}px`;
            btn.appendChild(ripple);
            ripple.addEventListener("animationend", () => ripple.remove());
        });
    });

    /* ---------- Toast ---------- */

    let toastTimer;
    function showToast(text) {
        toast.textContent = text;
        toast.classList.add("is-visible");
        clearTimeout(toastTimer);
        toastTimer = setTimeout(() => toast.classList.remove("is-visible"), 2200);
    }
})();
