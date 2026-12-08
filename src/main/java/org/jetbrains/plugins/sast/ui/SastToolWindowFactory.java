package org.jetbrains.plugins.sast.ui;

import com.google.errorprone.annotations.Var;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.plugins.sast.scan.JavaProjectScanner;
import org.jspecify.annotations.NonNull;

import javax.swing.*;
import java.awt.*;

public class SastToolWindowFactory implements ToolWindowFactory {


    @Override
    public void createToolWindowContent(@NonNull Project project, @NonNull ToolWindow toolWindow) {
        JButton scanButton = new JButton("扫描项目");
        JLabel status = new JLabel("准备扫描");
        JavaProjectScanner scanner = new JavaProjectScanner();
        scanButton.addActionListener(event -> {
            scanButton.setEnabled(false);
            status.setText("正在查找 Java 源文件…");

            new Task.Backgroundable(project, "查找 Java 源文件", true) {
                private int fileCount;

                @Override
                public void run(@NotNull ProgressIndicator indicator) {
                    fileCount = scanner.findJavaSourceFiles(project, indicator).size();
                }

                @Override
                public void onSuccess() {
                    status.setText("找到 " + fileCount + " 个 Java 源文件");
                }

                @Override
                public void onCancel() {
                    status.setText("已取消");
                }

                @Override
                public void onThrowable(@NotNull Throwable error) {
                    status.setText("查找 Java 源文件失败");
                }

                @Override
                public void onFinished() {
                    scanButton.setEnabled(true);
                }
            }.queue();
        });
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(scanButton);
        toolbar.add(status);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(toolbar,BorderLayout.NORTH);
        var content = ContentFactory.getInstance().createContent(panel, "", false);
        toolWindow.getContentManager().addContent(content);


    }
}
