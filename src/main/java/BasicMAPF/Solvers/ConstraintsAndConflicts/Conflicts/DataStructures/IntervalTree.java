package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures;

import BasicMAPF.Solvers.Move;

import java.util.ArrayList;
import java.util.List;

public class IntervalTree {
    private class IntervalNode {
        int start;
        int end;
        List<Move> moves;
        IntervalNode left, right;
        int max;
        int height;

        IntervalNode(Move move) {
            this.start = move.pair.getLowerBound();
            this.end = move.pair.getUpperBound();
            this.max = end;
            this.moves = new ArrayList<>();
            this.moves.add(move);
            this.height = 1;
        }

        void updateMax() {
            this.max = Math.max(end, Math.max(
                    left != null ? left.max : Integer.MIN_VALUE,
                    right != null ? right.max : Integer.MIN_VALUE
            ));
        }

        void updateHeight() {
            this.height = Math.max(getHeight(left), getHeight(right)) + 1;
        }

        int getHeight(IntervalNode node) {
            return node == null ? 0 : node.height;
        }

        int getBalance() {
            return getHeight(left) - getHeight(right);
        }
    }

    private IntervalNode root;
    private int size = 0;

    private IntervalNode rightRotate(IntervalNode y) {
        IntervalNode x = y.left;
        IntervalNode T2 = x.right;

        x.right = y;
        y.left = T2;

        y.updateHeight();
        y.updateMax();
        x.updateHeight();
        x.updateMax();

        return x;
    }

    private IntervalNode leftRotate(IntervalNode x) {
        IntervalNode y = x.right;
        IntervalNode T2 = y.left;

        y.left = x;
        x.right = T2;

        x.updateHeight();
        y.updateHeight();
        x.updateMax();
        y.updateMax();

        return y;
    }

    private IntervalNode insert(IntervalNode node, Move move) {
        if (node == null) {
            size++;
            return new IntervalNode(move);
        }
        if (move.pair.getLowerBound() < node.start) {
            node.left = insert(node.left, move);
        } else {
            node.right = insert(node.right, move);
        }

        node.updateHeight();
        node.updateMax();
        return balance(node);
    }

    private IntervalNode balance(IntervalNode node) {
        int balance = node.getBalance();

        // Left Left Case (单旋转右)
        if (balance > 1 && node.left.getBalance() >= 0) {
            return rightRotate(node);
        }
        // Right Right Case (单旋转左)
        if (balance < -1 && node.right.getBalance() <= 0) {
            return leftRotate(node);
        }
        // Left Right Case (双旋转：左后右)
        if (balance > 1 && node.left.getBalance() < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        // Right Left Case (双旋转：右后左)
        if (balance < -1 && node.right.getBalance() > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }


    public List<Move> search(IntervalNode node, int start, int end) {
        List<Move> result = new ArrayList<>();
        if (node == null) return result;
        if (node.start <= end && node.end >= start) {
            result.addAll(node.moves);
        }
        if (node.left != null && node.left.max >= start) {
            result.addAll(search(node.left, start, end));
        }
        if (node.right != null && node.start <= end) {
            result.addAll(search(node.right, start, end));
        }
        return result;
    }

    public boolean hasIntersection(int start, int end) {
        return !search(root, start, end).isEmpty();
    }

    public void addMove(Move move) {
        if (hasIntersection(move.pair.getLowerBound(), move.pair.getUpperBound())) {
            root = insert(root, move);
        }
    }

    public int getSize() {
        return size;
    }

    // Method to collect all moves without external parameters
    public List<Move> collectAllMoves() {
        List<Move> moves = new ArrayList<>();
        inorderTraversal(root, moves);
        return moves;
    }

    // Helper method for in-order traversal to collect moves
    private void inorderTraversal(IntervalNode node, List<Move> moves) {
        if (node == null) return;
        inorderTraversal(node.left, moves);
        moves.addAll(node.moves);
        inorderTraversal(node.right, moves);
    }
}

