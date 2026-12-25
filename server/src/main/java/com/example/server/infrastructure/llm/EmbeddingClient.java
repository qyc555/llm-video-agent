package com.example.server.infrastructure.llm;

import java.util.List;

/**
 * 文本向量化端口：分块、检索只依赖该接口，可替换为任意 Embedding 服务实现。
 */
public interface EmbeddingClient {

    List<Double> embed(String text);
}
