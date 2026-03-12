
class TravelMode {
    int modeId;
    String modeName;
    String description;

    public TravelMode(int modeId, String modeName, String description) {
        this.modeId = modeId;
        this.modeName = modeName;
        this.description = description;

    }
    public String getModeName()
    {
        return description;
    }
    public String getDescription()
    {
        return description;
    }

    public String toString() {
        return "TravelMode{" +
                "ID=" + modeId +
                ", Name='" + modeName + '\'' +
                ", Description='" + description + '\'' +
                '}';
    }
}