package com.github.genhaosan233.mysastplugin.inspection;

import com.intellij.codeInspection.LocalInspectionTool;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.psi.*;
import org.jetbrains.annotations.NotNull;


public class WeakHashInspection extends LocalInspectionTool {
    @Override
    public @NotNull PsiElementVisitor buildVisitor(
            @NotNull ProblemsHolder holder, boolean isOnTheFly) {
        return new JavaElementVisitor() {
            @Override
            public void visitMethodCallExpression(@NotNull PsiMethodCallExpression call) {
                if(!"getInstance".equals(call.getMethodExpression().getReferenceName())){
                    return;
                }
                PsiMethod method = call.resolveMethod();
                PsiClass owner=method==null?null:method.getContainingClass();
                if (owner ==null || !"java.security.MessageDigest".equals(owner.getQualifiedName())){
                    return ;
                }
                PsiExpression[] arguments = call.getArgumentList().getExpressions();
                if (arguments.length > 0
                        && arguments[0] instanceof PsiLiteralExpression literal
                        && literal.getValue() instanceof String algorithm
                        && "MD5".equalsIgnoreCase(algorithm)) {
                    holder.registerProblem(literal, "SAST detected MD5. Review its use for security.");
                }

            }
        };
    }
}