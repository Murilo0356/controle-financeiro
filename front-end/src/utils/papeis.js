export const ROTULOS_PAPEL = {
    DONO: "Dono",
    EDITOR: "Editor",
    VISUALIZADOR: "Visualizador"
};

export function podeEditar(papel) {
    return papel === "DONO" || papel === "EDITOR";
}
