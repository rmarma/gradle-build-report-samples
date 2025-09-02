import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.flow.FlowProviders
import org.gradle.api.flow.FlowScope
import org.gradle.internal.build.event.BuildEventListenerRegistryInternal
import org.gradle.kotlin.dsl.always
import org.gradle.kotlin.dsl.registerIfAbsent
import javax.inject.Inject

abstract class BuildOperationsPlugin : Plugin<Project> {

    @get:Inject
    abstract val buildEventListenerRegistryInternal: BuildEventListenerRegistryInternal

    @get:Inject
    abstract val flowScope: FlowScope

    @get:Inject
    abstract val flowProviders: FlowProviders

    override fun apply(target: Project) {
        val service = target.gradle.sharedServices.registerIfAbsent("buildOperationsService", BuildOperationsService::class)
        flowScope.always(BuildOperationsFlowAction::class) {
            parameters {
                buildWorkResult.set(flowProviders.buildWorkResult)
            }
        }
        buildEventListenerRegistryInternal.onOperationCompletion(service)
    }
}
