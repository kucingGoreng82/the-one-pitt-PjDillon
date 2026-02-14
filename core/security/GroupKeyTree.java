/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package core.security;

import core.DTNHost;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;


public class GroupKeyTree {
	
	private BigInteger p;
	private BigInteger g;

	private GroupTreeNode root;
	private Map<DTNHost, GroupTreeNode> leaves = new HashMap<>();

	public GroupKeyTree(){
		SecureRandom rnd = new SecureRandom();
		this.p = BigInteger.probablePrime(128, rnd);
		this.g = BigInteger.valueOf(2);
	}

	// public void createRoot(DTNHost host){
	// 	DhNode dh = new DhNode(p, g);
    //     GroupTreeNode node = new GroupTreeNode(host, dh);
	// 	node.groupKey = dh.getPublicKey();
	// 	root = node;
	// 	nodes.put(host, node);
	// }

	// public GroupTreeNode findParent() {
	// 	Queue<GroupTreeNode> q = new LinkedList<>();
	// 	q.add(root);
	// 	while (!q.isEmpty()) {
	// 		GroupTreeNode n = q.poll();
	// 		if (n.child.size() < 2) return n;
	// 		q.addAll(n.child);
	// 	}
	// 	return null;
	// }

	public void joinNode(DTNHost host){
		GroupTreeNode leaf = new GroupTreeNode();
		leaf.host = host;
		leaf.dh = new DhNode(p, g);
		leaf.groupKey = leaf.dh.getPublicKey();

		if (root == null) {
			root = leaf;
			leaves.put(host, leaf);
			return;
		}

		GroupTreeNode target = findInsert();
		GroupTreeNode parent = new GroupTreeNode();
		GroupTreeNode oldParent = target.parent;

		parent.left = target;
		parent.right = leaf;

		parent.parent = oldParent;

		target.parent = parent;
		leaf.parent = parent;

		// parent.parent = sibling.parent;

		if (oldParent == null) {
			root = parent;
		} else {
			if (oldParent.left == target) {
				oldParent.left = parent;
			} else {
				oldParent.right = parent;
			}
		}
		leaves.put(host, leaf);
		recomputeKey(parent);
		distributeGroupKey();
	}

	public void leaveNode(DTNHost host){
		GroupTreeNode leaf = leaves.get(host);
		if(leaf == null) return;

		GroupTreeNode parent = leaf.parent;
		if (parent == null) {
			root = null;
			leaves.remove(host);
			return;
		}
		GroupTreeNode sibling = (parent.left == leaf) ? parent.right : parent.left;
		sibling.parent = parent.parent;

		if (parent.parent == null) {
			root = sibling;
		} else {
			if (parent.parent.left == parent) {
				parent.parent.left = sibling;
			} else {
				parent.parent.right = sibling;
			}
		}
		leaves.remove(host);
		recomputeKey(sibling);
		distributeGroupKey();
	}

	private void recomputeKey(GroupTreeNode node) {
		while (node!= null) {
			if (!node.isLeaf()) {
				if (node.left == null || node.right == null) {
					throw new IllegalStateException("Invalid TGDH ");
				}

				if (node.dh == null) {
					node.dh = new DhNode(p, g);
				}

				node.groupKey = node.left.groupKey.modPow(node.dh.getPrivateKey(), p);
			}
			node = node.parent;
		}
	}

	private GroupTreeNode findInsert() {
		Queue<GroupTreeNode> q = new LinkedList<>();
		q.add(root);

		while (!q.isEmpty()) {
			GroupTreeNode n = q.poll();
			if (n.isLeaf()) {
				return n;
			}

			if(n.left != null) q.add(n.left);
			if(n.right != null) q.add(n.right);
		}
		return null;
	}

	// private GroupTreeNode rightMostLeaf(GroupTreeNode node){
		
	// 	if(node == null) return null;

	// 	if (node.isLeaf()) {
	// 		return node;
	// 	}

	// 	GroupTreeNode right = rightMostLeaf(node.right);
	// 	if (right != null) {
	// 		return right;
	// 	}

	// 	return rightMostLeaf(node.left);
	// }

	// private void propagateKey (GroupTreeNode node){
	// 	if(node.parent == null) return;
	// 	BigInteger newKey = node.parent.dh.computeShareKey(node.groupKey);

	// 	node.parent.groupKey = newKey;
	// 	propagateKey(node.parent);
	// }

	private void distributeGroupKey(){
		BigInteger g = root.groupKey;
		for(GroupTreeNode leaf : leaves.values()){
			leaf.groupKey = g;
		}
	}

	public boolean contains(DTNHost host) {
		return leaves.containsKey(host);
	}

	public GroupTreeNode getRoot(){
		return root;
	}
}
