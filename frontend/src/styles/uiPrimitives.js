/*
 * Shared class patterns for the whole app. Prefer these over ad-hoc strings so
 * spacing, radii, focus states and colors stay consistent between pages.
 */
const focusRing =
    "focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-secondary focus-visible:ring-offset-2";

export const ui = {
    // Typography
    pageTitle:
        "text-2xl sm:text-3xl font-bold font-primary text-gray-900 tracking-tight",
    pageSubtitle: "text-sm text-gray-500 mt-1",
    sectionLabel:
        "text-xs font-semibold uppercase tracking-widest text-gray-500",

    // Surfaces
    card: "bg-white border border-gray-200 rounded-2xl shadow-sm",
    cardInteractive:
        "bg-white border border-gray-200 rounded-2xl shadow-sm transition-all duration-200 hover:shadow-md hover:border-gray-300",
    popover:
        "bg-white border border-gray-200 rounded-xl shadow-lg",

    // Buttons
    btnBase: `inline-flex items-center justify-center gap-2 rounded-xl text-sm font-medium transition-colors disabled:opacity-50 disabled:pointer-events-none ${focusRing}`,
    btnPrimary: `inline-flex items-center justify-center gap-2 rounded-xl px-4 py-2.5 text-sm font-medium bg-primary text-primary-foreground hover:bg-gray-700 transition-colors disabled:opacity-50 disabled:pointer-events-none ${focusRing}`,
    btnSecondary: `inline-flex items-center justify-center gap-2 rounded-xl px-4 py-2.5 text-sm font-medium bg-secondary text-secondary-foreground hover:bg-secondary/85 transition-colors disabled:opacity-50 disabled:pointer-events-none ${focusRing}`,
    btnOutline: `inline-flex items-center justify-center gap-2 rounded-xl px-4 py-2.5 text-sm font-medium bg-white text-gray-700 border border-gray-200 hover:bg-gray-50 hover:border-gray-300 transition-colors disabled:opacity-50 disabled:pointer-events-none ${focusRing}`,
    btnGhost: `inline-flex items-center justify-center gap-2 rounded-xl px-3 py-2 text-sm font-medium text-gray-600 hover:bg-gray-100 hover:text-gray-900 transition-colors disabled:opacity-50 disabled:pointer-events-none ${focusRing}`,
    btnDanger: `inline-flex items-center justify-center gap-2 rounded-xl px-4 py-2.5 text-sm font-medium bg-red-600 text-white hover:bg-red-700 transition-colors disabled:opacity-50 disabled:pointer-events-none ${focusRing}`,

    // Form controls
    searchContainer:
        "bg-white border border-gray-200 rounded-xl px-3.5 py-2.5 shadow-sm focus-within:border-secondary focus-within:ring-2 focus-within:ring-secondary/30 transition-colors",

    input: "w-full bg-white border border-gray-200 rounded-xl px-4 py-2.5 text-sm text-gray-900 placeholder:text-gray-400 focus:outline-none focus:border-secondary focus:ring-2 focus:ring-secondary/30 transition-colors",

    inputBase:
        "w-full bg-white border rounded-xl pl-10 pr-4 py-2.5 text-sm text-gray-900 placeholder:text-gray-400 focus:outline-none focus:ring-2 transition-colors",

    inputIdle:
        "border-gray-200 focus:border-secondary focus:ring-secondary/30",

    inputError:
        "border-red-300 focus:border-red-400 focus:ring-red-200 bg-red-50/30",

    textarea:
        "w-full bg-white border border-gray-200 rounded-xl px-4 py-3 text-sm text-gray-900 placeholder:text-gray-400 focus:outline-none focus:border-secondary focus:ring-2 focus:ring-secondary/30 transition-colors",

    select: "w-full bg-white border border-gray-200 rounded-xl px-4 py-2.5 text-sm text-gray-900 focus:outline-none focus:border-secondary focus:ring-2 focus:ring-secondary/30 transition-colors",

    // Feedback
    badge:
        "inline-flex items-center gap-1 rounded-full bg-gray-100 px-2.5 py-0.5 text-xs font-medium text-gray-600",
    iconTile:
        "flex items-center justify-center rounded-full bg-gray-100 text-gray-400",
    emptyState:
        "flex flex-col items-center justify-center text-center py-16 px-6",

    focusRing,
};
