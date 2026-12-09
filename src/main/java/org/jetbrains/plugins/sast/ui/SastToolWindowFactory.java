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
import org.jetbrains.plugins.sast.scan.ScanFinding;
import org.jspecify.annotations.NonNull;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;

import org.jetbrains.plugins.sast.scan.ScanFinding;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.util.List;

public class SastToolWindowFactory implements ToolWindowFactory {


    @Override
    public void createToolWindowContent(@NonNull Project project, @NonNull ToolWindow toolWindow) {
        JButton scanButton = new JButton("扫描项目");
        JLabel status = new JLabel("准备扫描");
        JavaProjectScanner scanner = new JavaProjectScanner();
        JTree resultTree = new JTree(new DefaultMutableTreeNode("弱哈希"));
        scanButton.addActionListener(event -> {
            scanButton.setEnabled(false);
            status.setText("正在查找 Java 源文件…");

            new Task.Backgroundable(project, "查找 Java 源文件", true) {

                private List<ScanFinding> findings;

                @Override
                public void run(@NotNull ProgressIndicator indicator) {
                    findings = scanner.scanWeakHashes(project, indicator);
                }

                @Override
                public void onSuccess() {
                    status.setText("发现 " + findings.size() + " 处弱哈希用法");
                    DefaultMutableTreeNode root = new DefaultMutableTreeNode("弱哈希");
                    for (ScanFinding finding : findings) {
                        root.add(new DefaultMutableTreeNode(finding));
                    }

                    resultTree.setModel(new DefaultTreeModel(root));
                    resultTree.expandRow(0);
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
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultTree), BorderLayout.CENTER);
        var content = ContentFactory.getInstance().createContent(panel, "", false);
        toolWindow.getContentManager().addContent(content);


    }
}
