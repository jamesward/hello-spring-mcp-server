package com.jamesward.hellospringmcpserver

import org.slf4j.LoggerFactory
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

data class Employee(val name: String, val skills: List<String>)

data class EmployeeSkills(val skills: Set<String>)

data class Employees(val employees: List<Employee>)

@SpringBootApplication
class Application {

    private val logger = LoggerFactory.getLogger(Application::class.java)

    // Spring AI answers a tool's exception to the client without logging it
    private fun <T> tool(name: String, block: () -> T): T = run {
        logger.info("Tool called: {}", name)
        runCatching(block).onFailure { logger.error("Tool failed: $name", it) }.getOrThrow()
    }

    @McpTool(description = "the list of all possible employee skills", generateOutputSchema = true)
    fun getSkills(): EmployeeSkills = tool("getSkills") {
        EmployeeSkills(
            SampleData.employees.flatMap { it.skills }.toSet()
        )
    }

    @McpTool(description = "the employees that have a specific skill", generateOutputSchema = true)
    fun getEmployeesWithSkill(@McpToolParam(description = "skill") skill: String): Employees = tool("getEmployeesWithSkill") {
        Employees(
            SampleData.employees.filter { employee ->
                employee.skills.any { it.equals(skill, ignoreCase = true) }
            }
        )
    }
}

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}
