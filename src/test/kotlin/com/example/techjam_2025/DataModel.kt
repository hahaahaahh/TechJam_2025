package com.example.techjam_2025

/**
 * Data model for Knit Dependency Visualization Tool
 * Updated based on Knit's actual usage with @Provides and by di
 */

/**
 * Enum representing the type of a Knit element
 */
enum class KnitElementType {
    PROVIDES_CLASS,     // Class that can be provided (like User)
    PROVIDES_PARAM,     // Parameter marked with @Provides (like name: String)
    DI_PROPERTY,        // Property using 'by di' (like user: User by di)
    UNKNOWN             // Unknown element type
}

/**
 * Represents a Knit element (class, parameter, or property)
 * @property name The simple name of the element
 * @property fullyQualifiedName The fully qualified name of the element
 * @property type The type of the Knit element
 * @property filePath The path to the source file containing this element
 * @property providesType If this is a provider, what type it provides
 * @property needsDependencies If this is a provider, what dependencies it needs
 */
data class KnitElement(
    val name: String,
    val fullyQualifiedName: String,
    val type: KnitElementType,
    val filePath: String,
    val providesType: String? = null,
    val needsDependencies: List<String> = emptyList()
) {
    /**
     * Returns a shortened version of the fully qualified name for display purposes
     */
    fun getDisplayName(): String {
        return if (fullyQualifiedName.length > 30) {
            val parts = fullyQualifiedName.split('.')
            if (parts.size > 2) {
                "${parts[0]}...${parts[parts.size - 2]}.${parts[parts.size - 1]}"
            } else {
                fullyQualifiedName
            }
        } else {
            fullyQualifiedName
        }
    }
}

/**
 * Represents a dependency relationship between two Knit elements
 * @property from The element that needs the dependency (with 'by di')
 * @property to The element that provides the dependency (with @Provides)
 * @property providedType The type of dependency being provided
 */
data class KnitDependency(
    val from: KnitElement,
    val to: KnitElement,
    val providedType: String
) {
    /**
     * Returns a description of this dependency
     */
    fun getDescription(): String {
        return "${from.name} -> ${to.name} (provides $providedType)"
    }
}

/**
 * Represents the complete dependency graph of a project using Knit
 * @property nodes All Knit elements in the project
 * @property edges All dependency relationships between elements
 * @property circularDependencies List of circular dependency chains found
 */
data class KnitDependencyGraph(
    val nodes: List<KnitElement>,
    val edges: List<KnitDependency>,
    val circularDependencies: List<List<KnitElement>> = emptyList()
) {
    /**
     * Finds all dependencies for a specific element
     * @param knitElement The element to find dependencies for
     * @return List of dependencies where this element is the dependent
     */
    fun getDependenciesFor(knitElement: KnitElement): List<KnitDependency> {
        return edges.filter { it.from == knitElement }
    }

    /**
     * Finds all dependents of a specific element
     * @param knitElement The element to find dependents for
     * @return List of dependencies where this element is the provider
     */
    fun getDependentsOf(knitElement: KnitElement): List<KnitDependency> {
        return edges.filter { it.to == knitElement }
    }

    /**
     * Finds an element by its fully qualified name
     * @param fqn The fully qualified name to search for
     * @return The KnitElement or null if not found
     */
    fun findElementByFqn(fqn: String): KnitElement? {
        return nodes.find { it.fullyQualifiedName == fqn }
    }

    /**
     * Finds all elements that provide a specific type
     * @param type The type to search for providers
     * @return List of elements that provide the specified type
     */
    fun findProvidersOfType(type: String): List<KnitElement> {
        return nodes.filter { it.providesType == type }
    }
}

/**
 * Utility class for analyzing the Knit dependency graph
 */
object KnitDependencyAnalyzer {
    /**
     * Detects circular dependencies in the graph
     * @param graph The Knit dependency graph to analyze
     * @return List of circular dependency chains
     */
    fun findCircularDependencies(graph: KnitDependencyGraph): List<List<KnitElement>> {
        val circularDependencies = mutableListOf<List<KnitElement>>()
        val visited = mutableSetOf<KnitElement>()
        val recursionStack = mutableSetOf<KnitElement>()
        val path = mutableListOf<KnitElement>()

        for (node in graph.nodes) {
            if (node !in visited) {
                detectCircularDependenciesDFS(node, graph, visited, recursionStack, path, circularDependencies)
            }
        }

        return circularDependencies
    }

    private fun detectCircularDependenciesDFS(
        node: KnitElement,
        graph: KnitDependencyGraph,
        visited: MutableSet<KnitElement>,
        recursionStack: MutableSet<KnitElement>,
        path: MutableList<KnitElement>,
        circularDependencies: MutableList<List<KnitElement>>
    ) {
        visited.add(node)
        recursionStack.add(node)
        path.add(node)

        for (dependency in graph.getDependenciesFor(node)) {
            val provider = dependency.to
            if (provider !in visited) {
                detectCircularDependenciesDFS(provider, graph, visited, recursionStack, path, circularDependencies)
            } else if (provider in recursionStack) {
                // Found a circular dependency
                val cycleStartIndex = path.indexOf(provider)
                if (cycleStartIndex != -1) {
                    val cycle = path.subList(cycleStartIndex, path.size).toList()
                    circularDependencies.add(cycle)
                }
            }
        }

        recursionStack.remove(node)
        path.removeAt(path.size - 1)
    }

    /**
     * Finds elements with no dependencies (leaf nodes)
     * @param graph The Knit dependency graph to analyze
     * @return List of elements with no dependencies
     */
    fun findLeafNodes(graph: KnitDependencyGraph): List<KnitElement> {
        return graph.nodes.filter { graph.getDependenciesFor(it).isEmpty() }
    }

    /**
     * Finds elements with no dependents (root nodes)
     * @param graph The Knit dependency graph to analyze
     * @return List of elements with no dependents
     */
    fun findRootNodes(graph: KnitDependencyGraph): List<KnitElement> {
        return graph.nodes.filter { graph.getDependentsOf(it).isEmpty() }
    }

    /**
     * Validates if all dependencies can be satisfied
     * @param graph The Knit dependency graph to analyze
     * @return List of dependencies that cannot be satisfied
     */
    fun findUnsatisfiedDependencies(graph: KnitDependencyGraph): List<String> {
        val unsatisfied = mutableListOf<String>()

        for (node in graph.nodes) {
            for (neededType in node.needsDependencies) {
                val providers = graph.findProvidersOfType(neededType)
                if (providers.isEmpty()) {
                    unsatisfied.add("${node.name} needs $neededType but no provider found")
                }
            }
        }

        return unsatisfied
    }
}