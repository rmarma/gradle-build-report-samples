import org.gradle.api.internal.tasks.execution.ExecuteTaskBuildOperationType
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import org.gradle.internal.operations.BuildOperationDescriptor
import org.gradle.internal.operations.BuildOperationListener
import org.gradle.internal.operations.OperationFinishEvent
import org.gradle.internal.operations.OperationIdentifier
import org.gradle.internal.operations.OperationProgressEvent
import org.gradle.internal.operations.OperationStartEvent

abstract class BuildOperationsService : BuildService<BuildServiceParameters.None>, BuildOperationListener {

    private val locker: Any = Any()

    private val operationsData: StringBuilder = StringBuilder()

    fun operationsDataAndClear(): String = synchronized(locker) {
        operationsData.toString().also { operationsData.clear() }
    }

    override fun started(buildOperation: BuildOperationDescriptor, startEvent: OperationStartEvent) {}

    override fun progress(operationIdentifier: OperationIdentifier, progressEvent: OperationProgressEvent) {}

    override fun finished(buildOperation: BuildOperationDescriptor, finishEvent: OperationFinishEvent) {
        handle(buildOperation = buildOperation, finishEvent = finishEvent)
    }

    private fun handle(buildOperation: BuildOperationDescriptor, finishEvent: OperationFinishEvent) {
        synchronized(locker) {
            val details = buildOperation.details
            val result = finishEvent.result
            if (details is ExecuteTaskBuildOperationType.Details && result is ExecuteTaskBuildOperationType.Result) {
                handleExecuteTaskBuildOperationType(
                    buildOperation = buildOperation,
                    finishEvent = finishEvent,
                    details = details,
                    result = result,
                )
            } else {
                operationsData.appendLine(
                    value = buildString {
                        append("${finishEvent.startTime} - ${buildOperation.displayName}")
                        append(" - ${finishEvent.endTime - finishEvent.startTime}ms")
                    }
                )
            }
        }
    }

    private fun handleExecuteTaskBuildOperationType(
        buildOperation: BuildOperationDescriptor,
        finishEvent: OperationFinishEvent,
        details: ExecuteTaskBuildOperationType.Details,
        result: ExecuteTaskBuildOperationType.Result,
    ) {
        val taskId = details.taskId
        val taskPath = details.taskPath
        val buildPath = details.buildPath
        val taskClass = details.taskClass
        val cachingDisabledReasonCategory = result.cachingDisabledReasonCategory
        val cachingDisabledReasonMessage = result.cachingDisabledReasonMessage
        val isActionable = result.isActionable
        val isIncremental = result.isIncremental
        val originBuildInvocationId = result.originBuildInvocationId
        val originExecutionTime = result.originExecutionTime
        val skipMessage = result.skipMessage
        val skipReasonMessage = result.skipReasonMessage
        val upToDateMessages = result.upToDateMessages
        operationsData.appendLine(
            value = buildString {
                append("${finishEvent.startTime} - ${buildOperation.displayName}")
                append(" - ${finishEvent.endTime - finishEvent.startTime}ms")
                append(", taskId=$taskId, taskPath=$taskPath, buildPath=$buildPath, taskClass=${taskClass.simpleName}")
                append(", cachingDisabledReasonCategory=$cachingDisabledReasonCategory")
                append(", cachingDisabledReasonMessage=$cachingDisabledReasonMessage")
                append(", isActionable=$isActionable, isIncremental=$isIncremental")
                append(", originBuildInvocationId=$originBuildInvocationId, originExecutionTime=$originExecutionTime")
                append(", skipMessage=$skipMessage, skipReasonMessage=$skipReasonMessage")
                append(", upToDateMessages=$upToDateMessages")
            }
        )
    }
}
