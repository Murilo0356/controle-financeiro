import { Navigate, Outlet } from "react-router-dom";

function RotaProtegida() {
    const token = localStorage.getItem("token");
    const usuario = localStorage.getItem("usuarioLogado");

    return token && usuario ? <Outlet /> : <Navigate to="/login" replace />;
}

export default RotaProtegida;
