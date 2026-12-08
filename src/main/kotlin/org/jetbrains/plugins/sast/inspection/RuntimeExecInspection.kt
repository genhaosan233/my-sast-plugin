package org.jetbrains.plugins.sast.inspection

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.JavaElementVisitor
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiNewExpression

/**
 * First SAST rule: flag APIs that can start an operating-system process.
 *
 * Resolving the called method/constructor keeps this rule focused on the JDK
 * APIs instead of reporting every method that happens to be named "exec".
 */
class RuntimeExecInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : JavaElementVisitor() {
            override fun visitMethodCallExpression(expression: PsiMethodCallExpression) {
                super.visitMethodCallExpression(expression)

                val method = expression.resolveMethod()
                if (method?.name == "exec" &&
                    method.containingClass?.qualifiedName == "java.lang.Runtime"
                ) {
                    holder.registerProblem(
                        expression.methodExpression,
                        "Command execution may allow injection when input is not trusted"
                    )
                }
            }

            override fun visitNewExpression(expression: PsiNewExpression) {
                super.visitNewExpression(expression)

                val constructor = expression.resolveConstructor()
                if (constructor?.containingClass?.qualifiedName == "java.lang.ProcessBuilder") {
                    holder.registerProblem(
                        expression,
                        "ProcessBuilder starts an operating-system process; validate input carefully"
                    )
                }
            }
        }
    }
}
