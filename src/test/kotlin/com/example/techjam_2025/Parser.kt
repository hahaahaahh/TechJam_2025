package com.example.techjam_2025

/**
 * Parser/Analyzer for Knit Dependency Visualization Tool
 * Updated to handle Knit's @Provides and 'by di' syntax
 */

import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.ProjectRootManager
import com.intellij.psi.*
import com.intellij.psi.search.FilenameIndex
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.util.PsiTreeUtil

/**
 * Main analyzer class that processes source code and builds the Knit dependency graph
 */
class KnitPsiAnalyzer(private val project: Project) {

    // Get the project's source roots
    private val sourceRoots = ProjectRootManager.getInstance(project).contentSourceRoots

    // Create a global search scope for the entire project
    private val searchScope = GlobalSearchScope.projectScope(project)

    // Cache for resolved classes to improve performance
    private val classCache = mutableMapOf<String, PsiClass?>()

    /**
     * Analyzes the entire project and builds a Knit dependency graph
     */
    fun analyzeProject(): KnitDependencyGraph {
        val nodes = mutableListOf<KnitElement>()
        val edges = mutableListOf<KnitDependency>()

        // Find all Java and Kotlin files in the project
        val javaFiles = findFilesByExtension("java")
        val kotlinFiles = findFilesByExtension("kt")

        // Process all Java files
        javaFiles.forEach { file ->
            processJavaFile(file as PsiJavaFile, nodes, edges)
        }

        // Process all Kotlin files
        kotlinFiles.forEach { file ->
            processKotlinFile(file, nodes, edges)
        }

        // Detect circular dependencies
        val circularDependencies = KnitDependencyAnalyzer.findCircularDependencies(
            KnitDependencyGraph(nodes, edges)
        )

        return KnitDependencyGraph(nodes, edges, circularDependencies)
    }

    /**
     * Finds all files with the given extension in the project
     */
    private fun findFilesByExtension(extension: String): Array<PsiFile> {
        val virtualFiles = FilenameIndex.getAllFilesByExt(project, extension, searchScope)
        val psiManager = PsiManager.getInstance(project)
        return virtualFiles.mapNotNull { psiManager.findFile(it) }.toTypedArray()
    }


    /**
     * Processes a Java file to find Knit elements and dependencies
     */
    private fun processJavaFile(file: PsiJavaFile, nodes: MutableList<KnitElement>, edges: MutableList<KnitDependency>) {
        // Visit all classes in the file
        file.accept(object : JavaRecursiveElementVisitor() {
            override fun visitClass(psiClass: PsiClass) {
                super.visitClass(psiClass)

                // Check if this class has @Provides annotation
                if (hasProvidesAnnotation(psiClass)) {
                    // Create a KnitElement for the class
                    val knitElement = createProvidesClassElement(psiClass, file)
                    nodes.add(knitElement)

                    // Find dependencies in this class
                    findDependenciesInClass(psiClass, knitElement, edges, nodes)
                }

                // Check for properties using 'by di' (in Kotlin this would be different)
                findDiProperties(psiClass, nodes, edges)
            }
        })
    }

    /**
     * Processes a Kotlin file to find Knit elements and dependencies
     */
    private fun processKotlinFile(file: PsiFile, nodes: MutableList<KnitElement>, edges: MutableList<KnitDependency>) {
        // In a real implementation, we would use KtElementVisitor for Kotlin files
        // For this example, we'll look for classes and properties
        file.accept(object : PsiRecursiveElementVisitor() {
            override fun visitElement(element: PsiElement) {
                if (element is PsiClass) {
                    // Check if this class has @Provides annotation
                    if (hasProvidesAnnotation(element)) {
                        val knitElement = createProvidesClassElement(element, file)
                        nodes.add(knitElement)
                        findDependenciesInClass(element, knitElement, edges, nodes)
                    }

                    // Check for properties using 'by di'
                    findDiProperties(element, nodes, edges)
                }
                super.visitElement(element)
            }
        })
    }

    /**
     * Checks if a class has the @Provides annotation
     */
    private fun hasProvidesAnnotation(psiClass: PsiClass): Boolean {
        val annotations = psiClass.modifierList?.annotations ?: return false
        return annotations.any { it.qualifiedName == "Provides" }
    }

    /**
     * Creates a KnitElement for a class with @Provides annotation
     */
    private fun createProvidesClassElement(psiClass: PsiClass, file: PsiFile): KnitElement {
        // Get the type this class provides (its own type)
        val providesType = psiClass.qualifiedName ?: psiClass.name ?: "Unknown"

        // Get dependencies needed by this class (constructor parameters)
        val needsDependencies = mutableListOf<String>()
        for (constructor in psiClass.constructors) {
            for (parameter in constructor.parameters) {
                val paramType = (parameter.type as? PsiType)?.canonicalText ?: "Unknown"
                needsDependencies.add(paramType)
            }
        }

        return KnitElement(
            name = psiClass.name ?: "Unknown",
            fullyQualifiedName = providesType,
            type = KnitElementType.PROVIDES_CLASS,
            filePath = file.virtualFile?.path ?: "",
            providesType = providesType,
            needsDependencies = needsDependencies
        )
    }

    /**
     * Finds dependencies in a class and adds them to the edges list
     */
    private fun findDependenciesInClass(
        psiClass: PsiClass,
        knitElement: KnitElement,
        edges: MutableList<KnitDependency>,
        nodes: MutableList<KnitElement>
    ) {
        // Find constructor parameters with @Provides
        findProvidesParameters(psiClass, knitElement, edges, nodes)
    }

    /**
     * Finds constructor parameters with @Provides annotation
     */
    private fun findProvidesParameters(
        psiClass: PsiClass,
        knitElement: KnitElement,
        edges: MutableList<KnitDependency>,
        nodes: MutableList<KnitElement>
    ) {
        for (constructor in psiClass.constructors) {
            for (parameter in constructor.parameters) {
                val providesAnnotation = (parameter as? PsiModifierListOwner)?.modifierList?.findAnnotation("Provides")
                if (providesAnnotation != null) {
                    // This parameter is marked with @Provides
                    val paramType = (parameter.type as? PsiType)?.canonicalText ?: "Unknown"

                    // Create a KnitElement for this provider parameter
                    val paramElement = KnitElement(
                        name = parameter.name ?: "unknown",
                        fullyQualifiedName = "${knitElement.fullyQualifiedName}.${parameter.name}",
                        type = KnitElementType.PROVIDES_PARAM,
                        filePath = knitElement.filePath,
                        providesType = paramType
                    )
                    nodes.add(paramElement)

                    // Add dependency from the class to the parameter
                    edges.add(
                        KnitDependency(
                            from = knitElement,
                            to = paramElement,
                            providedType = paramType
                        )
                    )
                }
            }
        }
    }

    /**
     * Finds properties using 'by di' syntax
     */
    private fun findDiProperties(
        psiClass: PsiClass,
        nodes: MutableList<KnitElement>,
        edges: MutableList<KnitDependency>
    ) {
        // This is a simplified version - in a real implementation, you would need to
        // parse Kotlin-specific PSI elements to find 'by di' properties

        for (field in psiClass.fields) {
            // Check if this field has a comment or annotation indicating 'by di'
            // In a real implementation, you would parse the actual Kotlin syntax
            if (field.name?.contains("di", ignoreCase = true) == true ||
                field.docComment?.text?.contains("by di") == true) {

                val fieldType = field.type.canonicalText

                // Create a KnitElement for this DI property
                val diElement = KnitElement(
                    name = field.name ?: "unknown",
                    fullyQualifiedName = "${psiClass.qualifiedName}.${field.name}",
                    type = KnitElementType.DI_PROPERTY,
                    filePath = psiClass.containingFile?.virtualFile?.path ?: "",
                    needsDependencies = listOf(fieldType)
                )
                nodes.add(diElement)

                // Try to find a provider for this type
                val provider = nodes.find { it.providesType == fieldType }
                if (provider != null) {
                    edges.add(
                        KnitDependency(
                            from = diElement,
                            to = provider,
                            providedType = fieldType
                        )
                    )
                }
            }
        }
    }
}

/**
 * Extension function to find a specific annotation on a PsiModifierListOwner
 */
fun PsiModifierListOwner.findAnnotation(annotationName: String): PsiAnnotation? {
    return this.modifierList?.annotations?.firstOrNull {
        it.qualifiedName == annotationName || it.qualifiedName?.endsWith(".${annotationName}") == true
    }
}

/**
 * Sample usage of the analyzer
 */
fun main() {
    println("Knit Dependency Analyzer")
    println("========================")

    // This would be provided by the IntelliJ platform in a real plugin
    // val project = e.getData(PlatformDataKeys.PROJECT)

    // For demonstration, we'll create a sample graph instead
    val userClass = KnitElement(
        "User", "com.example.User", KnitElementType.PROVIDES_CLASS,
        "src/main/java/com/example/User.kt", "com.example.User", listOf("String")
    )

    val nameParam = KnitElement(
        "name", "com.example.UserService.name", KnitElementType.PROVIDES_PARAM,
        "src/main/java/com/example/UserService.kt", "String"
    )

    val userProperty = KnitElement(
        "user", "com.example.UserService.user", KnitElementType.DI_PROPERTY,
        "src/main/java/com/example/UserService.kt", needsDependencies = listOf("com.example.User")
    )

    val nodes = listOf(userClass, nameParam, userProperty)
    val edges = listOf(
        KnitDependency(userClass, nameParam, "String"),
        KnitDependency(userProperty, userClass, "com.example.User")
    )

    val graph = KnitDependencyGraph(nodes, edges)

    println("Found ${graph.nodes.size} Knit elements:")
    graph.nodes.forEach {
        println("  - ${it.name} (${it.type}) - provides: ${it.providesType ?: "none"}")
    }

    println("\nFound ${graph.edges.size} dependencies:")
    graph.edges.forEach { println("  - ${it.getDescription()}") }

    // Analyze the graph
    val circularDeps = KnitDependencyAnalyzer.findCircularDependencies(graph)
    val leafNodes = KnitDependencyAnalyzer.findLeafNodes(graph)
    val rootNodes = KnitDependencyAnalyzer.findRootNodes(graph)
    val unsatisfied = KnitDependencyAnalyzer.findUnsatisfiedDependencies(graph)

    println("\nAnalysis:")
    println("- Circular dependencies: ${circularDeps.size}")
    println("- Leaf nodes: ${leafNodes.joinToString { it.name }}")
    println("- Root nodes: ${rootNodes.joinToString { it.name }}")
    println("- Unsatisfied dependencies: ${unsatisfied.size}")
    unsatisfied.forEach { println("  - $it") }
}