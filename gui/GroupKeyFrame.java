/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package gui;

import core.security.GroupKeyTree;
import javax.swing.*;

/**
 * Graphical User Interface for simulator
 *
 */
public class GroupKeyFrame extends JFrame {
	private GroupKeyPanel panel;

	public GroupKeyFrame (GroupKeyTree tree) {
		setTitle("TGDH Group Key Tree");
		setSize(800, 600);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		panel = new GroupKeyPanel(tree);
		add(panel);
		setVisible(true);
	}

	public void refresh(){
		panel.refresh();
	}
}
