package com.ifpr.backend.ia;

import java.util.Map;

public interface GeradorDeTexto {

    String modelo();

    String gerarJson(String instrucaoDeSistema, String pedido, Map<String, Object> esquema);
}
