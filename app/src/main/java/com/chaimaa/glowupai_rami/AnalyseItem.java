package com.chaimaa.glowupai_rami;

public class AnalyseItem {

    private final String id;
    private final String titre;
    private final String forme;
    private final String teint;
    private final String conseil;

    public AnalyseItem(String id, String titre, String forme,
                       String teint, String conseil) {
        this.id      = id;
        this.titre   = titre;
        this.forme   = forme;
        this.teint   = teint;
        this.conseil = conseil;
    }

    public String getId()           { return id; }
    public String getTitre()        { return titre; }
    public String getForme()        { return forme; }
    public String getTeint()        { return teint; }
    public String getConseil()      { return conseil; }

    public String getFormeTeint()   { return forme + " \u00b7 " + teint; }
}