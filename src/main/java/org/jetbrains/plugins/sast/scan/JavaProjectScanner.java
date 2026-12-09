package org.jetbrains.plugins.sast.scan;

import com.intellij.codeInspection.InspectionManager;
import com.intellij.codeInspection.ProblemDescriptor;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.ide.highlighter.JavaFileType;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.roots.GeneratedSourcesFilter;
import com.intellij.openapi.roots.ProjectFileIndex;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.*;
import com.intellij.psi.util.PsiTreeUtil;
import org.jetbrains.plugins.template.inspection.WeakHashInspection;

import java.util.ArrayList;
import java.util.List;

public class JavaProjectScanner {
    public List<VirtualFile> findJavaSourceFiles(Project project, ProgressIndicator indicator){
        return DumbService.getInstance(project).runReadActionInSmartMode(() ->{
            ProjectFileIndex index = ProjectFileIndex.getInstance((project));
            ArrayList<VirtualFile> files = new ArrayList<>();
            index.iterateContent(file ->{
                indicator.checkCanceled();
                if (!file.isDirectory()
                        && file.getFileType() == JavaFileType.INSTANCE
                        && index.isInSourceContent(file)
                        && !GeneratedSourcesFilter.isGeneratedSourceByAnyFilter(file,project)){
                    files.add(file);
                }
                return true;
            });
            return files;
        });
    }
    public List<ScanFinding> scanWeakHashes(Project project, ProgressIndicator indicator){
        DumbService dumbService = DumbService.getInstance(project);
        List<ScanFinding> findings = new ArrayList<>();
        for (VirtualFile file : findJavaSourceFiles(project, indicator)){
            indicator.checkCanceled();
            List<ScanFinding> fileResults = dumbService.runReadActionInSmartMode(()->{
                if (!file.isValid()){
                    return List.of();
                }
                PsiFile psiFile = PsiManager.getInstance(project).findFile(file);
                if(!(psiFile instanceof PsiJavaFile)){
                    return List.of();
                }
                Document document = PsiDocumentManager.getInstance(project)
                        .getLastCommittedDocument(psiFile);
                if (document == null) {
                    return List.of();
                }

                ProblemsHolder holder = new ProblemsHolder(InspectionManager.getInstance(project), psiFile, false);
                PsiElementVisitor visitor = new WeakHashInspection().buildVisitor(holder, false);
                PsiTreeUtil.processElements(psiFile,element ->{
                    indicator.checkCanceled();
                    element.accept(visitor);
                    return true;
                });
                List<ScanFinding> findingsInFile = new ArrayList<>();

                for (ProblemDescriptor problem : holder.getResults()) {
                    PsiElement element = problem.getPsiElement();
                    if (element == null) {
                        continue;
                    }

                    int line = document.getLineNumber(element.getTextOffset()) + 1;
                    findingsInFile.add(new ScanFinding(
                            file.getPath(), line, problem.getDescriptionTemplate()));
                }
                return findingsInFile;


            });
            findings.addAll(fileResults);
        }
        return findings;
    }

}
