/**
 * 可观测性:提供请求/任务级别的追踪上下文与埋点入口。
 *
 * <p>{@code AgentTelemetry} 以 ThreadLocal 维护 traceId,记录模型调用、阶段耗时与成本,
 * 供 AgentLoop、Checkpoint 与前端"分析详情"读取。
 */
package com.example.server.observability;
