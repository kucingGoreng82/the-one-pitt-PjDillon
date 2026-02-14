/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package gui;

import core.security.GroupKeyTree;
import core.security.GroupTreeNode;
import java.awt.*;
import javax.swing.*;

/**
 * Graphical User Interface for simulator
 *
 */
public class GroupKeyPanel extends JPanel {
	private GroupKeyTree tree;
	private static final int NODE_SIZE = 30;
	private static final int LEVEL_GAP = 70;
	private static final int H_GAP = 40;

	public GroupKeyPanel(GroupKeyTree tree) {
		this.tree = tree;
		setBackground(Color.white);
	}

	public void refresh() {
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g){
		super.paintComponent(g);
		if(tree == null || tree.getRoot() == null) return;

		int panelWidth = getWidth();
		drawNode(g, tree.getRoot(), panelWidth/2, 40, panelWidth/4);
	}

	private void drawNode(Graphics g, GroupTreeNode node, int x, int y, int offset){
		if (node.parent == null) {
			g.setColor(Color.red); //root
		} else if (node.isLeaf()){
			g.setColor(Color.GREEN); //leaf
		} else {
			g.setColor(Color.pink); //intermediate
		}

		g.fillOval(x - NODE_SIZE/2, y - NODE_SIZE/2, NODE_SIZE, NODE_SIZE);
		g.setColor(Color.black);
		g.drawOval(x - NODE_SIZE/2, y - NODE_SIZE/2, NODE_SIZE, NODE_SIZE);

		if (node.host != null) {
			g.drawString(node.host.toString(), x - 10, y - 20);
		}

		// int n = node.child.size();
		// if(n == 0) return;

		// int dynamicGap = Math.max(H_GAP, offset * 2 / Math.max(1, n - 1));

		// int startX = x - (n - 1) * dynamicGap / 2;
		// int step = (offset * 2) / Math.max(1, n - 1);

		int childY = y + LEVEL_GAP;

		// for(int i = 0; i < n; i++){
		// 	GroupTreeNode children = node.child.get(i);
		// 	int childX = startX + i * dynamicGap;

		// 	g.drawLine(x, y + NODE_SIZE / 2, childX, childY - NODE_SIZE /2);

		// 	drawNode(g, children, childX, childY, offset / 2);
		// }

		if (node.left != null) {
			int childX = x - offset;
			g.drawLine(x, y + NODE_SIZE/2, childX, childY - NODE_SIZE/2);
			drawNode(g, node.left, childX, childY, offset / 2);
		}

		if (node.right != null) {
			int childX = x + offset;
			g.drawLine(x, y + NODE_SIZE/2, childX, childY - NODE_SIZE/2);
			drawNode(g, node.right, childX, childY, offset / 2);
		}
	}
}
