/**
 * 领域模型与跨层契约:纯数据载体,不依赖 Spring、MyBatis 或任何外部 SDK。
 *
 * <ul>
 *   <li>{@code analysis} — 分析模式、任务状态/阶段、事件、路由决策、失败任务视图、反馈</li>
 *   <li>{@code agent} — Agent 状态机(计划/批评/结果)</li>
 *   <li>{@code context} — 视频上下文、分段、转写片段、证据命中与检索意图</li>
 * </ul>
 *
 * <p>所有模块共享这里的类型,保证 controller、service、provider 之间的数据结构唯一。
 */
package com.example.server.domain;
