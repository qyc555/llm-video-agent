/**
 * 基础设施适配层:把外部供应商能力封装成可替换的端口与实现。
 *
 * <ul>
 *   <li>{@code llm} — {@code AgentModel} 端口 + DeepSeek 实现({@code DeepSeekAgentModel});
 *       {@code ChatGateway} 统一处理重试/超时/预算/遥测,{@code AgentPrompts} 集中提示词模板</li>
 *   <li>{@code storage} — {@code ObjectStorage} 端口 + MinIO 实现</li>
 *   <li>{@code vector} — {@code VectorStore} 端口 + Qdrant 实现</li>
 *   <li>{@code media} — FFmpeg/OCR/ASR/yt-dlp 等本地或第三方媒体处理</li>
 * </ul>
 *
 * <p>扩展方式:新增供应商时实现对应端口并注册为 Spring Bean,业务层代码无需修改;
 * 若同一端口存在多个实现,用 {@code @Primary} 或 {@code @Qualifier} 指定默认实现。
 */
package com.example.server.infrastructure;
