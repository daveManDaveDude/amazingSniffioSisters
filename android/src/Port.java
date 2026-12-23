package uk.co.davemandave.sniffiosisters.tv;

// Thin platform boundary shared by the Android View and browser Canvas.
interface Port {
    int get(int key);
    void put(int key, int value);
    void sound(int id);
    void music(int id);
    void leave();
    void fullscreen();
    void style(boolean retro);
    void image(int id, double sx, double sy, double sw, double sh, double x, double y, double w, double h, boolean flip, double alpha);
    void box(double x, double y, double w, double h, double r, int color);
    void line(double x1, double y1, double x2, double y2, int color);
    void text(String label, double x, double y, double size, int color, double max);
}
