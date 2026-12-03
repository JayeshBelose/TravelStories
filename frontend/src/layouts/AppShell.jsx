import { useEffect, useState } from "react";
import { Outlet, useLocation } from "react-router-dom";
import * as DialogPrimitive from "@radix-ui/react-dialog";
import { Menu, X } from "lucide-react";

/**
 * Responsive application frame: fixed sidebar on large screens, a top bar with
 * a slide-in drawer on smaller screens. `renderSidebar` receives
 * `{ onNavigate }` so the drawer closes after navigating.
 */
export default function AppShell({ renderSidebar, mainId }) {
    const [drawerOpen, setDrawerOpen] = useState(false);
    const location = useLocation();

    useEffect(() => {
        const frame = requestAnimationFrame(() => setDrawerOpen(false));
        return () => cancelAnimationFrame(frame);
    }, [location.pathname]);

    return (
        <div className="min-h-screen bg-background lg:flex">
            <a
                href={`#${mainId}`}
                className="sr-only focus:not-sr-only focus:fixed focus:left-3 focus:top-3 focus:z-[60] focus:rounded-lg focus:bg-white focus:px-3 focus:py-2 focus:text-sm focus:font-medium focus:text-gray-900 focus:shadow-lg"
            >
                Skip to content
            </a>

            {/* Desktop sidebar */}
            <aside className="sticky top-0 hidden h-screen w-64 flex-shrink-0 lg:block">
                {renderSidebar({})}
            </aside>

            {/* Mobile top bar */}
            <header className="sticky top-0 z-40 flex items-center justify-end bg-primary px-4 py-2 text-primary-foreground shadow-sm lg:hidden">
                <DialogPrimitive.Root
                    open={drawerOpen}
                    onOpenChange={setDrawerOpen}
                >
                    <DialogPrimitive.Trigger asChild>
                        <button
                            type="button"
                            aria-label="Open navigation menu"
                            className="flex h-10 w-10 items-center justify-center rounded-xl text-primary-foreground transition-colors hover:bg-white/10"
                        >
                            <Menu size={20} aria-hidden="true" />
                        </button>
                    </DialogPrimitive.Trigger>
                    <DialogPrimitive.Portal>
                        <DialogPrimitive.Overlay className="fixed inset-0 z-50 bg-primary/60 backdrop-blur-[2px] data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:fade-in-0" />
                        <DialogPrimitive.Content
                            aria-describedby={undefined}
                            className="fixed inset-y-0 left-0 z-50 w-72 max-w-[85vw] shadow-xl duration-200 data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:slide-out-to-left data-[state=open]:slide-in-from-left"
                        >
                            <DialogPrimitive.Title className="sr-only">
                                Navigation menu
                            </DialogPrimitive.Title>
                            {renderSidebar({
                                onNavigate: () => setDrawerOpen(false),
                            })}
                            <DialogPrimitive.Close
                                aria-label="Close navigation menu"
                                className="absolute right-3 top-3 flex h-9 w-9 items-center justify-center rounded-xl text-primary-foreground/80 transition-colors hover:bg-white/10 hover:text-primary-foreground"
                            >
                                <X size={18} aria-hidden="true" />
                            </DialogPrimitive.Close>
                        </DialogPrimitive.Content>
                    </DialogPrimitive.Portal>
                </DialogPrimitive.Root>
            </header>

            <main
                id={mainId}
                tabIndex={-1}
                className="min-w-0 flex-1 px-4 py-6 focus:outline-none sm:px-6 lg:px-10 lg:py-8"
            >
                <div className="mx-auto w-full max-w-6xl">
                    <Outlet />
                </div>
            </main>
        </div>
    );
}
