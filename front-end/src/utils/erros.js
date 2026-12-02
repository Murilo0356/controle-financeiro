export function extrairMensagem(erro, padrao) {
    const dados = erro?.response?.data;

    if (typeof dados === "string" && dados.trim()) return dados;

    return dados?.mensagem || padrao;
}
