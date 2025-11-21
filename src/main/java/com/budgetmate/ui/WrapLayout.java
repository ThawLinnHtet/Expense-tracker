package com.budgetmate.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * A layout manager that acts like FlowLayout but correctly wraps components.
 * It also supports different alignments and gaps.
 * Based on an improved FlowLayout concept, suitable for responsive card
 * layouts.
 */
public class WrapLayout implements LayoutManager, Serializable {
    public static final int LEFT = 0;
    public static final int CENTER = 1;
    public static final int RIGHT = 2;
    public static final int LEADING = 3;
    public static final int TRAILING = 4;

    int align;
    int hgap;
    int vgap;

    /**
     * Constructs a new WrapLayout with a default alignment of CENTER,
     * and a default 5-pixel horizontal and vertical gap.
     */
    public WrapLayout() {
        this(CENTER, 5, 5);
    }

    /**
     * Constructs a new WrapLayout with the specified alignment
     * and a default 5-pixel horizontal and vertical gap.
     * 
     * @param align the alignment value (LEFT, CENTER, RIGHT, LEADING, TRAILING)
     */
    public WrapLayout(int align) {
        this(align, 5, 5);
    }

    /**
     * Creates a new flow layout manager with the indicated alignment
     * and the indicated horizontal and vertical gaps.
     * 
     * @param align the alignment value
     * @param hgap  the horizontal gap
     * @param vgap  the vertical gap
     */
    public WrapLayout(int align, int hgap, int vgap) {
        this.align = align;
        this.hgap = hgap;
        this.vgap = vgap;
    }

    /**
     * Gets the alignment for this layout.
     * 
     * @return the alignment property
     */
    public int getAlignment() {
        return align;
    }

    /**
     * Sets the alignment for this layout.
     * 
     * @param align the alignment property
     */
    public void setAlignment(int align) {
        this.align = align;
    }

    /**
     * Gets the horizontal gap between components.
     * 
     * @return the horizontal gap
     */
    public int getHgap() {
        return hgap;
    }

    /**
     * Sets the horizontal gap between components.
     * 
     * @param hgap the horizontal gap
     */
    public void setHgap(int hgap) {
        this.hgap = hgap;
    }

    /**
     * Gets the vertical gap between components.
     * 
     * @return the vertical gap
     */
    public int getVgap() {
        return vgap;
    }

    /**
     * Sets the vertical gap between components.
     * 
     * @param vgap the vertical gap
     */
    public void setVgap(int vgap) {
        this.vgap = vgap;
    }

    /**
     * Adds the specified component to the layout. Not used by this class.
     * 
     * @param name the name of the component
     * @param comp the component to be added
     */
    public void addLayoutComponent(String name, Component comp) {
    }

    /**
     * Removes the specified component from the layout. Not used by this class.
     * 
     * @param comp the component to be removed
     */
    public void removeLayoutComponent(Component comp) {
    }

    /**
     * Returns the preferred size dimensions for this layout given the
     * <i>visible</i> components in the specified target container.
     * 
     * @param target the component which needs to be laid out
     * @return the preferred size dimensions
     */
    public Dimension preferredLayoutSize(Container target) {
        synchronized (target.getTreeLock()) {
            Dimension dim = new Dimension(0, 0);
            int nmembers = target.getComponentCount();
            boolean firstVisibleComponent = true;

            for (int i = 0; i < nmembers; i++) {
                Component m = target.getComponent(i);
                if (m.isVisible()) {
                    Dimension d = m.getPreferredSize();
                    if (firstVisibleComponent) {
                        firstVisibleComponent = false;
                    } else {
                        dim.width += hgap;
                    }
                    dim.width += d.width;
                    dim.height = Math.max(dim.height, d.height);
                }
            }

            Insets insets = target.getInsets();
            dim.width += insets.left + insets.right + hgap * 2;
            dim.height += insets.top + insets.bottom + vgap * 2;
            return dim;
        }
    }

    /**
     * Returns the minimum size dimensions for this layout given the
     * <i>visible</i> components in the specified target container.
     * 
     * @param target the component which needs to be laid out
     * @return the minimum size dimensions
     */
    public Dimension minimumLayoutSize(Container target) {
        synchronized (target.getTreeLock()) {
            Dimension dim = new Dimension(0, 0);
            int nmembers = target.getComponentCount();
            boolean firstVisibleComponent = true;

            for (int i = 0; i < nmembers; i++) {
                Component m = target.getComponent(i);
                if (m.isVisible()) {
                    Dimension d = m.getMinimumSize();
                    if (firstVisibleComponent) {
                        firstVisibleComponent = false;
                    } else {
                        dim.width += hgap;
                    }
                    dim.width += d.width;
                    dim.height = Math.max(dim.height, d.height);
                }
            }

            Insets insets = target.getInsets();
            dim.width += insets.left + insets.right + hgap * 2;
            dim.height += insets.top + insets.bottom + vgap * 2;
            return dim;
        }
    }

    /**
     * Lays out the container. This method lets each component take
     * its preferred size by reshaping the components in the
     * target container in order to satisfy the alignment and
     * gap constraints.
     * 
     * @param target the specified component being laid out
     */
    public void layoutContainer(Container target) {
        synchronized (target.getTreeLock()) {
            Insets insets = target.getInsets();
            int maxOnRowWidth = target.getSize().width - (insets.left + insets.right);

            int x = insets.left;
            int y = insets.top;

            int rowHeight = 0;
            List<Component> row = new ArrayList<>();

            for (Component m : target.getComponents()) {
                if (m.isVisible()) {
                    Dimension d = m.getPreferredSize();

                    // Check if component fits on current row
                    if (x + d.width + hgap > maxOnRowWidth && row.size() > 0) {
                        // Place current row and start a new one
                        layoutRow(row, rowHeight, maxOnRowWidth, x, y, insets);
                        x = insets.left;
                        y += rowHeight + vgap;
                        rowHeight = 0;
                        row.clear();
                    }

                    row.add(m);
                    x += d.width + hgap;
                    rowHeight = Math.max(rowHeight, d.height);
                }
            }

            // Layout the last row
            if (!row.isEmpty()) {
                layoutRow(row, rowHeight, maxOnRowWidth, x, y, insets);
            }
        }
    }

    private void layoutRow(List<Component> row, int rowHeight, int maxOnRowWidth, int currentX, int currentY,
            Insets insets) {
        int rowWidth = 0;
        for (Component c : row) {
            rowWidth += c.getPreferredSize().width + hgap;
        }
        rowWidth -= hgap; // Remove last hgap

        int startX;
        switch (align) {
            case LEFT:
                startX = insets.left;
                break;
            case CENTER:
                startX = (maxOnRowWidth - rowWidth) / 2 + insets.left;
                break;
            case RIGHT:
                startX = maxOnRowWidth - rowWidth + insets.left;
                break;
            case LEADING: // Use LEFT for LTR, RIGHT for RTL. Swing often maps LEADING to LEFT.
                startX = insets.left;
                break;
            case TRAILING: // Use RIGHT for LTR, LEFT for RTL. Swing often maps TRAILING to RIGHT.
                startX = maxOnRowWidth - rowWidth + insets.left;
                break;
            default:
                startX = insets.left;
                break;
        }

        int x = startX;
        for (Component c : row) {
            c.setLocation(x, currentY + (rowHeight - c.getPreferredSize().height) / 2); // Center vertically
            c.setSize(c.getPreferredSize());
            x += c.getSize().width + hgap;
        }
    }

    @Override
    public String toString() {
        String s = "";
        switch (align) {
            case LEFT:
                s = ",align=left";
                break;
            case CENTER:
                s = ",align=center";
                break;
            case RIGHT:
                s = ",align=right";
                break;
            case LEADING:
                s = ",align=leading";
                break;
            case TRAILING:
                s = ",align=trailing";
                break;
        }
        return getClass().getName() + "[hgap=" + hgap + ",vgap=" + vgap + s + "]";
    }
}
