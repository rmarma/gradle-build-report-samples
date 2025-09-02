import org.gradle.api.flow.BuildWorkResult
import org.gradle.api.flow.FlowAction
import org.gradle.api.flow.FlowParameters
import org.gradle.api.provider.Property
import org.gradle.api.services.ServiceReference
import org.gradle.api.tasks.Input

abstract class BuildEventsFlowAction : FlowAction<BuildEventsFlowAction.Params> {

    interface Params : FlowParameters {

        @get:ServiceReference
        val buildEventsService: Property<BuildEventsService>

        @get:Input
        val buildWorkResult: Property<BuildWorkResult>
    }

    override fun execute(parameters: Params) {
        println(
            buildString {
                with(parameters) {
                    appendLine()
                    appendLine("Build success: ${buildWorkResult.get().failure.isPresent.not()}")
                    appendLine(buildEventsService.get().eventsDataAndClear())
                }
            }
        )
    }
}
