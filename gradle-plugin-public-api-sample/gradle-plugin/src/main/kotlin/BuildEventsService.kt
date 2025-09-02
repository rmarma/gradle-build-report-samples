import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import org.gradle.tooling.events.FinishEvent
import org.gradle.tooling.events.OperationCompletionListener
import org.gradle.tooling.events.task.TaskFailureResult
import org.gradle.tooling.events.task.TaskFinishEvent
import org.gradle.tooling.events.task.TaskSkippedResult
import org.gradle.tooling.events.task.TaskSuccessResult

abstract class BuildEventsService : BuildService<BuildServiceParameters.None>, OperationCompletionListener {

    private val eventsData: StringBuilder = StringBuilder()

    fun eventsDataAndClear(): String = eventsData.toString().also { eventsData.clear() }

    override fun onFinish(event: FinishEvent) {
        handle(event)
    }

    private fun handle(event: FinishEvent) {
        when(event) {
            is TaskFinishEvent -> handleTaskFinishEvent(event = event)

            else -> eventsData.appendLine(value = "${event.eventTime} - ${event.displayName}")
        }
    }

    private fun handleTaskFinishEvent(event: TaskFinishEvent) {
        val descriptor = event.descriptor
        val taskPath = descriptor.taskPath
        val result = event.result
        val duration = result.endTime - result.startTime
        eventsData.appendLine(
            value = buildString {
                append("${event.eventTime} - ${event.displayName} - path=${taskPath}, duration=${duration}ms")
                when (result) {
                    is TaskSuccessResult -> {
                        append(", upToDate=${result.isUpToDate}")
                        append(", fromCache=${result.isFromCache}")
                        append(", incremental=${result.isIncremental}")
                        append(", executionReasons=${result.executionReasons}")
                    }

                    is TaskSkippedResult -> {
                        append(", skipMessage=${result.skipMessage}")
                    }

                    is TaskFailureResult -> {
                        append(", failures=${result.failures}")
                        append(", incremental=${result.isIncremental}")
                        append(", executionReasons=${result.executionReasons}")
                    }
                }
            }
        )
    }
}
