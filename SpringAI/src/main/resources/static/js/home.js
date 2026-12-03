/* ==========================================================
   Imagine Studio – home page behaviour (templates/index.html)
   ========================================================== */
(function () {
    "use strict";

    const $  = (sel) => document.querySelector(sel);
    const $$ = (sel) => document.querySelectorAll(sel);

    const form       = $("#promptForm");
    const input      = $("#promptInput");
    const field      = input.closest(".field");
    const charCount  = $("#charCount");
    const loader     = $("#loader");
    const loaderMsg  = $("#loaderMsg");
    const loaderTime = $("#loaderTime");
    const toast      = $("#toast");

    const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    /* ---------- Character counter ---------- */

    function updateCount() {
        charCount.textContent = `${input.value.length} / ${input.maxLength}`;
    }
    input.addEventListener("input", () => {
        updateCount();
        field.classList.remove("is-invalid");
    });
    updateCount();

    /* ---------- Typewriter placeholder ---------- */

    const samples = [
        "A lighthouse on a cliff during a thunderstorm…",
        "A tiny dragon sleeping in a teacup…",
        "Neon-lit Tokyo street in the rain, at night…",
        "A treehouse village in a giant redwood forest…"
    ];

    if (!reduceMotion) {
        let s = 0, c = 0, deleting = false;
        (function type() {
            const text = samples[s];
            c += deleting ? -1 : 1;
            input.setAttribute("placeholder", text.slice(0, c));

            let delay = deleting ? 30 : 60;
            if (!deleting && c === text.length) { deleting = true; delay = 1800; }
            else if (deleting && c === 0) { deleting = false; s = (s + 1) % samples.length; delay = 400; }
            setTimeout(type, delay);
        })();
    }

    /* ---------- Style chips (toggle one at a time) ---------- */

    let selectedStyle = "";
    $$(".chip--style").forEach((chip) => {
        chip.setAttribute("aria-pressed", "false");
        chip.addEventListener("click", () => {
            const isActive = chip.getAttribute("aria-pressed") === "true";
            $$(".chip--style").forEach((c) => c.setAttribute("aria-pressed", "false"));
            chip.setAttribute("aria-pressed", String(!isActive));
            selectedStyle = isActive ? "" : chip.dataset.style;
        });
    });

    /* ---------- Idea chips ---------- */

    $$(".chip--suggest").forEach((chip) => {
        chip.addEventListener("click", () => {
            input.value = chip.dataset.prompt;
            updateCount();
            field.classList.remove("is-invalid");
            input.focus();
            input.setSelectionRange(input.value.length, input.value.length);
        });
    });

    /* ---------- Ctrl / Cmd + Enter submits ---------- */

    input.addEventListener("keydown", (e) => {
        if (e.key === "Enter" && (e.ctrlKey || e.metaKey)) {
            e.preventDefault();
            form.requestSubmit ? form.requestSubmit() : form.submit();
        }
    });

    /* ---------- Submit → append style, show loader ---------- */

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

    form.addEventListener("submit", (e) => {
        let prompt = input.value.trim();
        if (!prompt) {
            e.preventDefault();
            field.classList.remove("is-invalid");
            void field.offsetWidth; // restart shake animation
            field.classList.add("is-invalid");
            input.focus();
            showToast("Please describe the image you want");
            return;
        }
        if (selectedStyle && !prompt.includes(selectedStyle)) {
            prompt = `${prompt}, ${selectedStyle}`;
        }
        input.value = prompt;
        showLoader();
    });

    // Reset the overlay when returning with the browser's Back button
    window.addEventListener("pageshow", (e) => { if (e.persisted) hideLoader(); });

    /* ---------- Spotlight following the cursor on the composer ---------- */

    form.addEventListener("mousemove", (e) => {
        const r = form.getBoundingClientRect();
        form.style.setProperty("--mx", `${e.clientX - r.left}px`);
        form.style.setProperty("--my", `${e.clientY - r.top}px`);
    });

    /* ---------- Button ripple ---------- */

    $$(".btn").forEach((btn) => {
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
