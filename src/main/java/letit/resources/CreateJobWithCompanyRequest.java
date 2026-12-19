package letit.resources;

import letit.schemas.FilePayload;
import letit.schemas.JobLocation;

public class CreateJobWithCompanyRequest {
    public String companyName;
    public String companyDescription;
    public String companyWebsite;
    public String jobTitle;
    public String jobDescription;
    public String jobHowToApply;
    public boolean jobPayInCryptocurrency = false;
    public FilePayload companyLogo;
    public JobLocation jobLocation = JobLocation.REMOTE;

    public CreateJobWithCompanyRequest(
            String companyName,
            String companyDescription,
            String companyWebsite,
            String jobTitle,
            String jobDescription,
            String jobHowToApply
    ) {
        this.companyName = companyName;
        this.companyDescription = companyDescription;
        this.companyWebsite = companyWebsite;
        this.jobTitle = jobTitle;
        this.jobDescription = jobDescription;
        this.jobHowToApply = jobHowToApply;
    }
}
