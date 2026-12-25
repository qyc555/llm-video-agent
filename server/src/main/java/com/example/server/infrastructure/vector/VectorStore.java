package com.example.server.infrastructure.vector;

import com.example.server.domain.context.VideoChunk;

import java.util.List;

/**
 * 向量存储端口：检索与清理只依赖该接口，不绑定具体向量数据库。
 *
 * <p>当前由 {@link QdrantVectorStore} 实现；Qdrant 不可用时业务侧仍可降级到内存向量与关键词检索。
 */
public interface VectorStore {

    void upsert(Long mediaId, List<VideoChunk> chunks);

    List<VectorHit> search(Long mediaId, List<Double> queryEmbedding, int limit);

    void deleteMedia(Long mediaId);

    record VectorHit(long startMs, long endMs, double score) {
    }
}
