import Sidebar from "@/components/sidebar/Sidebar";
import { useNavigate } from "react-router-dom";
import { useAuth } from "@/context/AuthContext";
import AppShell from "./AppShell";

export default function MainLayout() {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate("/login");
    };

    return (
        <AppShell
            mainId="main-content"
            renderSidebar={({ onNavigate }) => (
                <Sidebar
                    user={user}
                    onLogout={handleLogout}
                    onNavigate={onNavigate}
                />
            )}
        />
    );
}
