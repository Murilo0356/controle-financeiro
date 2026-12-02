import { Navigate, Outlet } from "react-router-dom";
import { TempoRealProvider } from "../../contexts/TempoRealContext";

function RotaProtegida() {
    const token = localStorage.getItem("token");
    const usuario = localStorage.getItem("usuarioLogado");

    if (!token || !usuario) {
        return <Navigate to="/login" replace />;
    }

    return (
        <TempoRealProvider>
            <Outlet />
        </TempoRealProvider>
    );
}

export default RotaProtegida;
