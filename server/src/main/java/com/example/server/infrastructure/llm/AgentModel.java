package com.example.server.infrastructure.llm;

import com.example.server.common.budget.AgentExecutionBudget;
import com.example.server.domain.agent.AnalysisResult;
import com.example.server.domain.agent.AgentState;
import com.example.server.domain.analysis.ModeClassification;
import com.example.server.domain.context.VideoChunk;
import com.example.server.domain.context.VideoRetrievalIntent;
import com.example.server.domain.context.VideoContext;
import dev.langchain4j.agent.tool.ToolSpecification;

import java.util.List;
import java.util.function.Function;

/**
 * 模型能力端口：Agent 编排、检索、分块等上层只依赖本接口，不关心底层厂商。
 *
 * <p>当前由 {@link DeepSeekAgentModel} 基于 OpenAI 兼容协议实现；未来切换模型厂商或接入
 * 本地模型，只需新增一个实现并注册为 Bean，业务编排代码无需改动。
 */
public interface AgentModel {

    AgentState.AgentPlan plan(VideoContext context, String modeInstruction);

    AgentState.AgentPlan replan(VideoContext context,
                                AgentState.AgentPlan currentPlan,
                                AgentState.CriticResult critique,
                                String modeInstruction);

    AgentState.AgentPlan repairPlan(VideoContext context,
                                    AgentState.AgentPlan invalidPlan,
                                    String modeInstruction);

    VideoRetrievalIntent planRetrieval(String goal);

    ModeClassification classifyMode(String goal);

    VideoChunk.ChunkSummary summarizeChunk(List<VideoContext.VideoSegment> segments);

    AnalysisResult execute(VideoContext context,
                           AgentState.AgentPlan plan,
                           AgentState.CriticResult previousCritique,
                           String modeInstruction);

    AgentState.CriticResult critique(VideoContext context,
                                     AgentState.AgentPlan plan,
                                     AnalysisResult result,
                                     String modeInstruction);

    String chatWithTools(String stage,
                         String systemPrompt,
                         String userPrompt,
                         List<ToolSpecification> toolSpecifications,
                         Function<String, String> toolExecutor,
                         int maxRounds);
}
