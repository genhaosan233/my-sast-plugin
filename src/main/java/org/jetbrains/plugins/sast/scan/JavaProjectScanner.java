package org.jetbrains.plugins.sast.scan;

import com.intellij.ide.highlighter.JavaFileType;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.roots.GeneratedSourcesFilter;
import com.intellij.openapi.roots.ProjectFileIndex;
import com.intellij.openapi.vfs.VirtualFile;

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
}
