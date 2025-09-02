import org.gradle.tooling.GradleConnector
import org.gradle.tooling.events.OperationType
import org.gradle.tooling.events.ProgressEvent
import org.gradle.tooling.events.task.TaskFailureResult
import org.gradle.tooling.events.task.TaskFinishEvent
import org.gradle.tooling.events.task.TaskSkippedResult
import org.gradle.tooling.events.task.TaskSuccessResult
import java.io.File

fun main(args: Array<String>) {
    val projectPath = args.firstOrNull() ?: ""
    if (args.size > 1) {
        error("Error: more than one argument (${args.size}). Use quotation marks: \"path to project\".")
    } else if (projectPath.isEmpty()) {
        error("Error: pass a project path in arguments.")
    }
    buildProject(path = projectPath, eventsHandler = EventsHandlerImpl())
}

private fun buildProject(path: String, eventsHandler: EventsHandler) {
    val project = File(path)
    check(value = project.isDirectory) {
        "Error: project path is not a directory or does not exist: $project"
    }
    val connector = GradleConnector.newConnector().apply {
        forProjectDirectory(project)
    }
    connector.connect().use { connection ->
        val build = connection.newBuild()
        build.forTasks(":build")
        build.addProgressListener({ event ->
            eventsHandler.handle(event = event)
        }, *OperationType.entries.toTypedArray())
        build.run()
    }
}

private fun interface EventsHandler {

    fun handle(event: ProgressEvent)
}

private class EventsHandlerImpl : EventsHandler {

    override fun handle(event: ProgressEvent) {
        when(event) {
            is TaskFinishEvent -> handleTaskFinishEvent(event = event)

            else -> println("${event.eventTime} - ${event.displayName}")
        }
    }

    private fun handleTaskFinishEvent(event: TaskFinishEvent) {
        val descriptor = event.descriptor
        val taskPath = descriptor.taskPath
        val pluginName = descriptor.originPlugin?.displayName
        val result = event.result
        val duration = result.endTime - result.startTime
        println(
            buildString {
                append("${event.eventTime} - ${event.displayName}")
                append(" - path=${taskPath}, duration=${duration}ms, plugin=${pluginName}")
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
