package com.knowledgeflow.ui;

import com.knowledgeflow.data.*;
import com.knowledgeflow.model.*;
import com.knowledgeflow.ui.components.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.Timer;

public class GraphVisualizerView extends JPanel {
    private static final long serialVersionUID = 1L;

    private GraphCanvas canvas;
    private JCheckBox chkPhysics;
    private JLabel lblStatus;

    public GraphVisualizerView() {
        setBackground(DarkTheme.BG_MAIN);
        setLayout(new BorderLayout(0, 10));
        initLayout();
    }

    private void initLayout() {
        // --- 1. Top Control Bar ---
        RoundedPanel controlBar = new RoundedPanel(12);
        controlBar.setLayout(new BorderLayout());
        controlBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Legend panel (Left side of top bar)
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        legendPanel.setOpaque(false);
        legendPanel.add(createLegendItem("Employees", DarkTheme.ACCENT_BLUE));
        legendPanel.add(createLegendItem("Skills & Tech", DarkTheme.ACCENT_GREEN));
        legendPanel.add(createLegendItem("Projects", DarkTheme.ACCENT_ORANGE));
        legendPanel.add(createLegendItem("Documents", DarkTheme.ACCENT_CYAN));

        // Interaction Instructions & Controls (Right side)
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actionPanel.setOpaque(false);

        lblStatus = new JLabel("Drag nodes to move. Mouse wheel to zoom. Left-click to select.");
        lblStatus.setFont(DarkTheme.FONT_SMALL);
        lblStatus.setForeground(DarkTheme.TEXT_SECONDARY);

        chkPhysics = new JCheckBox("Run Organic Physics", false);
        chkPhysics.setBackground(DarkTheme.BG_CARD);
        chkPhysics.setForeground(DarkTheme.TEXT_PRIMARY);
        chkPhysics.setFont(DarkTheme.FONT_SMALL);
        chkPhysics.setFocusable(false);
        chkPhysics.addActionListener(e -> canvas.setPhysicsEnabled(chkPhysics.isSelected()));

        RoundedButton btnReset = new RoundedButton("Reset Layout", true);
        btnReset.setPreferredSize(new Dimension(110, 28));
        btnReset.setFont(DarkTheme.FONT_SMALL);
        btnReset.addActionListener(e -> canvas.resetNodePositions());

        actionPanel.add(chkPhysics);
        actionPanel.add(btnReset);

        controlBar.add(legendPanel, BorderLayout.WEST);
        controlBar.add(actionPanel, BorderLayout.EAST);
        add(controlBar, BorderLayout.NORTH);

        // --- 2. Main Canvas ---
        canvas = new GraphCanvas();
        add(canvas, BorderLayout.CENTER);

        // --- 3. Bottom Status Bar ---
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);
        bottomBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 5));
        
        JLabel lblHint = new JLabel("Hint: Select a node to highlight its connections. Drag canvas to pan.", JLabel.LEFT);
        lblHint.setFont(DarkTheme.FONT_SMALL);
        lblHint.setForeground(DarkTheme.TEXT_SECONDARY);
        
        bottomBar.add(lblHint, BorderLayout.WEST);
        bottomBar.add(lblStatus, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);
    }

    private JPanel createLegendItem(String label, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        item.setOpaque(false);
        
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(0, 0, 10, 10);
            }
        };
        dot.setPreferredSize(new Dimension(10, 10));
        dot.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(DarkTheme.FONT_SMALL);
        lbl.setForeground(DarkTheme.TEXT_PRIMARY);

        item.add(dot);
        item.add(lbl);
        return item;
    }

    public void refreshGraphData() {
        canvas.loadGraph();
    }

    // ==========================================
    // INNER GRAPH CANVAS COMPONENT (Custom Paint)
    // ==========================================
    private class GraphCanvas extends JComponent {
        private static final long serialVersionUID = 1L;

        private Map<String, Node> nodes = new HashMap<>();
        private List<Edge> edges = new ArrayList<>();
        private Node selectedNode = null;
        private Node hoveredNode = null;
        
        // Navigation offsets
        private double zoomFactor = 1.0;
        private double panX = 0;
        private double panY = 0;
        private Point lastMousePos = null;

        // Force-Directed Layout parameters
        private boolean physicsEnabled = false;
        private Timer physicsTimer;
        private final double SPRING_LENGTH = 140.0;
        private final double K_SPRING = 0.08;      // Attraction force constant
        private final double K_REPULSION = 18000.0; // Repulsion constant
        private final double DAMPING = 0.85;        // Friction dampening
        private final double GRAVITY = 0.05;        // Pull toward center

        public GraphCanvas() {
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
            
            // Mouse Interaction Listeners
            MouseAdapter mouseHandler = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    lastMousePos = e.getPoint();
                    Point clickPos = transformPoint(e.getPoint());
                    
                    // 1. Detect if clicked on a node
                    selectedNode = null;
                    for (Node node : nodes.values()) {
                        if (node.contains(clickPos)) {
                            selectedNode = node;
                            setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                            lblStatus.setText("Inspecting: [" + node.id + "] " + node.name);
                            break;
                        }
                    }

                    if (selectedNode == null) {
                        setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                    }
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                    lastMousePos = null;
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (lastMousePos == null) return;

                    int dx = e.getX() - lastMousePos.x;
                    int dy = e.getY() - lastMousePos.y;

                    if (selectedNode != null) {
                        // Move dragged node (in graph coordinate space)
                        selectedNode.x += dx / zoomFactor;
                        selectedNode.y += dy / zoomFactor;
                    } else {
                        // Pan viewport
                        panX += dx;
                        panY += dy;
                    }
                    lastMousePos = e.getPoint();
                    repaint();
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    Point mousePos = transformPoint(e.getPoint());
                    Node oldHover = hoveredNode;
                    hoveredNode = null;
                    
                    for (Node node : nodes.values()) {
                        if (node.contains(mousePos)) {
                            hoveredNode = node;
                            break;
                        }
                    }

                    if (oldHover != hoveredNode) {
                        repaint();
                    }
                }

                @Override
                public void mouseWheelMoved(MouseWheelEvent e) {
                    double zoomDiv = 1.1;
                    if (e.getWheelRotation() < 0) {
                        // Zoom in
                        zoomFactor *= zoomDiv;
                    } else {
                        // Zoom out
                        zoomFactor /= zoomDiv;
                    }
                    // Restrict zoom limits
                    zoomFactor = Math.max(0.1, Math.min(zoomFactor, 5.0));
                    repaint();
                }
            };

            addMouseListener(mouseHandler);
            addMouseMotionListener(mouseHandler);
            addMouseWheelListener(mouseHandler);

            // Timer for physics layout
            physicsTimer = new Timer(30, ex -> {
                if (physicsEnabled) {
                    updatePhysics();
                    repaint();
                }
            });
            physicsTimer.start();
        }

        public void setPhysicsEnabled(boolean enabled) {
            this.physicsEnabled = enabled;
        }

        /**
         * Converts screen coordinates back to graph coordinates depending on pan and zoom.
         */
        private Point transformPoint(Point screenPoint) {
            int cx = (screenPoint.x - (int)panX - getWidth()/2);
            int cy = (screenPoint.y - (int)panY - getHeight()/2);
            return new Point((int)(cx / zoomFactor), (int)(cy / zoomFactor));
        }

        public void loadGraph() {
            KnowledgeBase kb = KnowledgeBase.getInstance();
            Graph graph = kb.getGraph();
            Map<String, Entity> entities = kb.getEntities();

            // Store current positions if nodes still exist
            Map<String, Point.Double> oldPositions = new HashMap<>();
            for (Node n : nodes.values()) {
                oldPositions.put(n.id, new Point.Double(n.x, n.y));
            }

            nodes.clear();
            edges.clear();

            // Load nodes
            int size = graph.getVertices().size();
            int idx = 0;
            for (String id : graph.getVertices()) {
                Entity ent = entities.get(id);
                if (ent == null) continue;

                Node node = new Node(id, ent.getName(), ent.getType());
                
                // Stable presentation layout: grouped lanes by entity type, no startup physics.
                int lane;
                String type = ent.getType();
                if ("EMPLOYEE".equalsIgnoreCase(type)) lane = 0;
                else if ("SKILL".equalsIgnoreCase(type)) lane = 1;
                else if ("PROJECT".equalsIgnoreCase(type)) lane = 2;
                else lane = 3;
                int inLane = 0;
                for (Node existing : nodes.values()) if (existing.type.equalsIgnoreCase(type)) inLane++;
                node.x = -360 + lane * 240;
                node.y = -220 + inLane * 95;
                nodes.put(id, node);
                idx++;
            }

            // Load unique edges
            Set<Edge> uniqueEdges = new HashSet<>();
            for (String v : graph.getVertices()) {
                for (Edge edge : graph.getEdges(v)) {
                    if (edge.getRelationshipType().equals("HAS_SKILL") ||
                        edge.getRelationshipType().equals("MEMBER_OF") ||
                        edge.getRelationshipType().equals("USES_TECH") ||
                        edge.getRelationshipType().equals("REFERS_TO")) {
                        uniqueEdges.add(edge);
                    }
                }
            }
            edges.addAll(uniqueEdges);
            
            selectedNode = null;
            hoveredNode = null;
            repaint();
        }

        public void resetNodePositions() {
            Map<String, Integer> counts = new HashMap<>();
            for (Node node : nodes.values()) {
                int lane;
                if ("EMPLOYEE".equalsIgnoreCase(node.type)) lane = 0;
                else if ("SKILL".equalsIgnoreCase(node.type)) lane = 1;
                else if ("PROJECT".equalsIgnoreCase(node.type)) lane = 2;
                else lane = 3;
                int row = counts.getOrDefault(node.type, 0);
                counts.put(node.type, row + 1);
                node.x = -360 + lane * 240;
                node.y = -220 + row * 95;
                node.vx = node.vy = 0;
            }
            zoomFactor = 1.0; panX = 0; panY = 0;
            repaint();
        }

        /**
         * Physics simulation: force-directed spring embedder layout.
         */
        private void updatePhysics() {
            if (nodes.isEmpty()) return;

            // 1. Repulsion between all pairs of nodes
            List<Node> nodeList = new ArrayList<>(nodes.values());
            for (int i = 0; i < nodeList.size(); i++) {
                Node n1 = nodeList.get(i);
                for (int j = i + 1; j < nodeList.size(); j++) {
                    Node n2 = nodeList.get(j);

                    double dx = n1.x - n2.x;
                    double dy = n1.y - n2.y;
                    double distSq = dx * dx + dy * dy;
                    double dist = Math.sqrt(distSq);

                    if (dist < 10) dist = 10; // Avoid division by zero

                    // Repulsion force = Kr / dist^2
                    double force = K_REPULSION / distSq;
                    double fx = (dx / dist) * force;
                    double fy = (dy / dist) * force;

                    // Push them apart
                    n1.vx += fx;
                    n1.vy += fy;
                    n2.vx -= fx;
                    n2.vy -= fy;
                }
            }

            // 2. Attraction along edges
            for (Edge edge : edges) {
                Node n1 = nodes.get(edge.getSourceId());
                Node n2 = nodes.get(edge.getTargetId());

                if (n1 == null || n2 == null) continue;

                double dx = n1.x - n2.x;
                double dy = n1.y - n2.y;
                double dist = Math.sqrt(dx * dx + dy * dy);
                if (dist < 1) dist = 1;

                // Hooke's Law: Force = K_spring * (dist - spring_length)
                double force = K_SPRING * (dist - SPRING_LENGTH);
                double fx = (dx / dist) * force;
                double fy = (dy / dist) * force;

                // Pull them together
                n1.vx -= fx;
                n1.vy -= fy;
                n2.vx += fx;
                n2.vy += fy;
            }

            // 3. Gravity pulling toward center and position updates
            for (Node n : nodeList) {
                // Ignore gravity/forces for the node being dragged by user
                if (n == selectedNode && lastMousePos != null) {
                    n.vx = 0;
                    n.vy = 0;
                    continue;
                }

                // Gravity pull towards center
                n.vx -= n.x * GRAVITY;
                n.vy -= n.y * GRAVITY;

                // Apply velocities
                n.x += n.vx;
                n.y += n.vy;

                // Apply damping (friction)
                n.vx *= DAMPING;
                n.vy *= DAMPING;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            Graphics2D g2 = (Graphics2D) g;
            DarkTheme.applyQualityHints(g2);
            
            // Draw background grid pattern
            g2.setColor(new Color(25, 25, 33));
            int gridSize = 40;
            for (int x = 0; x < getWidth(); x += gridSize) {
                g2.drawLine(x, 0, x, getHeight());
            }
            for (int y = 0; y < getHeight(); y += gridSize) {
                g2.drawLine(0, y, getWidth(), y);
            }

            // Store current transform to restore later
            AffineTransform saveAT = g2.getTransform();

            // Center of container
            int midX = getWidth() / 2;
            int midY = getHeight() / 2;

            // Apply Pan and Zoom Transforms
            g2.translate(midX + panX, midY + panY);
            g2.scale(zoomFactor, zoomFactor);

            // --- A. Draw Edges (Lines) ---
            g2.setStroke(new BasicStroke(1.5f));
            for (Edge edge : edges) {
                Node n1 = nodes.get(edge.getSourceId());
                Node n2 = nodes.get(edge.getTargetId());

                if (n1 == null || n2 == null) continue;

                // Color lines: highlight if either end is selected/hovered
                boolean highlight = (selectedNode != null && (selectedNode == n1 || selectedNode == n2)) ||
                                    (hoveredNode != null && (hoveredNode == n1 || hoveredNode == n2));

                if (highlight) {
                    g2.setColor(DarkTheme.ACCENT_PURPLE);
                    g2.setStroke(new BasicStroke(3.0f));
                } else {
                    g2.setColor(DarkTheme.BORDER);
                    g2.setStroke(new BasicStroke(1.5f));
                }

                g2.drawLine((int)n1.x, (int)n1.y, (int)n2.x, (int)n2.y);
                
                // Draw relationship label in center of edge if highlighted
                if (highlight) {
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g2.setColor(DarkTheme.TEXT_SECONDARY);
                    int midEdgeX = (int)((n1.x + n2.x) / 2);
                    int midEdgeY = (int)((n1.y + n2.y) / 2);
                    g2.drawString(edge.getRelationshipType(), midEdgeX - 25, midEdgeY - 5);
                }
            }

            // --- B. Draw Nodes (Circles) ---
            for (Node n : nodes.values()) {
                g2.setColor(n.getColor());
                
                // Draw glow border for selected / hovered
                if (n == selectedNode) {
                    g2.setColor(DarkTheme.TEXT_PRIMARY);
                    g2.fillOval((int)n.x - n.r - 4, (int)n.y - n.r - 4, n.d + 8, n.d + 8);
                    g2.setColor(n.getColor());
                } else if (n == hoveredNode) {
                    g2.setColor(new Color(255, 255, 255, 120));
                    g2.fillOval((int)n.x - n.r - 3, (int)n.y - n.r - 3, n.d + 6, n.d + 6);
                    g2.setColor(n.getColor());
                }

                // Node circle
                g2.fillOval((int)n.x - n.r, (int)n.y - n.r, n.d, n.d);
                
                // Inside text (abbreviated ID e.g. EMP1)
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g2.setColor(DarkTheme.TEXT_PRIMARY);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (int)n.x - fm.stringWidth(n.id) / 2;
                int ty = (int)n.y + fm.getAscent() / 2 - 2;
                g2.drawString(n.id, tx, ty);

                // Label below node
                g2.setFont(DarkTheme.FONT_SMALL);
                g2.setColor(n == selectedNode ? DarkTheme.ACCENT_CYAN : DarkTheme.TEXT_PRIMARY);
                fm = g2.getFontMetrics();
                tx = (int)n.x - fm.stringWidth(n.name) / 2;
                ty = (int)n.y + n.r + fm.getAscent() + 2;
                
                // Soft background rectangle for node labels to stand out
                g2.setColor(new Color(13, 13, 17, 180));
                g2.fillRoundRect(tx - 6, ty - fm.getAscent() - 1, fm.stringWidth(n.name) + 12, fm.getHeight() + 2, 6, 6);
                
                g2.setColor(n == selectedNode ? DarkTheme.ACCENT_CYAN : DarkTheme.TEXT_PRIMARY);
                g2.drawString(n.name, tx, ty);
            }

            // Restore original transforms
            g2.setTransform(saveAT);
        }
    }

    // ==========================================
    // REUSABLE GRAPH NODE DATA STRUCT
    // ==========================================
    private static class Node {
        String id;
        String name;
        String type;
        double x, y;
        double vx = 0, vy = 0; // Velocities
        int r = 24;            // Radius
        int d = 48;            // Diameter

        public Node(String id, String name, String type) {
            this.id = id;
            this.name = name;
            this.type = type;
        }

        public Color getColor() {
            if (type.equals("Employee")) return DarkTheme.ACCENT_BLUE;
            if (type.equals("Skill")) return DarkTheme.ACCENT_GREEN;
            if (type.equals("Project")) return DarkTheme.ACCENT_ORANGE;
            if (type.equals("Document")) return DarkTheme.ACCENT_CYAN;
            return DarkTheme.TEXT_SECONDARY;
        }

        public boolean contains(Point p) {
            double dx = p.x - x;
            double dy = p.y - y;
            return (dx * dx + dy * dy) <= (r * r);
        }
    }
}
