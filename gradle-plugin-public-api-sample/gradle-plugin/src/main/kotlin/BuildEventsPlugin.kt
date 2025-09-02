import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.flow.FlowProviders
import org.gradle.api.flow.FlowScope
import org.gradle.build.event.BuildEventsListenerRegistry
import org.gradle.kotlin.dsl.always
import org.gradle.kotlin.dsl.registerIfAbsent
import javax.inject.Inject

abstract class BuildEventsPlugin : Plugin<Project> {

    @get:Inject
    abstract val buildEventsListenerRegistry: BuildEventsListenerRegistry

    @get:Inject
    abstract val flowScope: FlowScope

    @get:Inject
    abstract val flowProviders: FlowProviders

    override fun apply(target: Project) {
        val service = target.gradle.sharedServices.registerIfAbsent("buildEventsService", BuildEventsService::class)
        flowScope.always(BuildEventsFlowAction::class) {
            parameters {
                buildWorkResult.set(flowProviders.buildWorkResult)
            }
        }
        buildEventsListenerRegistry.onTaskCompletion(service)
    }
}
