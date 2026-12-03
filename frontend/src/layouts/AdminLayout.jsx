import AdminSidebar from "@/components/sidebar/AdminSidebar";
import { useNavigate } from "react-router-dom";
import { useAuth } from "@/context/AuthContext";
import AppShell from "./AppShell";

export default function AdminLayout() {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate("/login");
    };

    return (
        <AppShell
            mainId="admin-content"
            renderSidebar={({ onNavigate }) => (
                <AdminSidebar
                    user={user}
                    onLogout={handleLogout}
                    onNavigate={onNavigate}
                />
            )}
        />
    );
}
