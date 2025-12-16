package Com.researchplatform.model;

public class Dataset {
    private int id;
    private String name;
    private String description;
    private String dataType;
    private double fileSize;
    private String fileFormat;
    private String accessLevel;
    private String createdDate;
    private int projectId;
    private int createdBy;
    private String createdAt;

    // Constructors
    public Dataset() {}

    public Dataset(int id, String name, String description, String dataType, double fileSize, 
                  String fileFormat, String accessLevel, String createdDate, int projectId, int createdBy) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.dataType = dataType;
        this.fileSize = fileSize;
        this.fileFormat = fileFormat;
        this.accessLevel = accessLevel;
        this.createdDate = createdDate;
        this.projectId = projectId;
        this.createdBy = createdBy;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }
    public double getFileSize() { return fileSize; }
    public void setFileSize(double fileSize) { this.fileSize = fileSize; }
    public String getFileFormat() { return fileFormat; }
    public void setFileFormat(String fileFormat) { this.fileFormat = fileFormat; }
    public String getAccessLevel() { return accessLevel; }
    public void setAccessLevel(String accessLevel) { this.accessLevel = accessLevel; }
    public String getCreatedDate() { return createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}