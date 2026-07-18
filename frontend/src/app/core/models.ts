// Shapes mirror the CredX Spring Boot API exactly.

export type UserRole = 'ROLE_STUDENT' | 'ROLE_EMPLOYER';
export type SkillProficiency = 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED';
export type SkillSource = 'MANUAL' | 'RESUME';

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface AuthResponse {
  userId: string;
  email: string;
  role: UserRole;
  accessToken: string;
  tokenType: string;
  expiresInMs: number;
}

export interface SkillResponse {
  id: string;
  name: string;
  category: string | null;
  proficiency: SkillProficiency;
  source: SkillSource;
}

export interface SkillRequest {
  name: string;
  category?: string | null;
  proficiency: SkillProficiency;
}

export interface StudentProfileRequest {
  fullName: string;
  phone?: string;
  location?: string;
  degree?: string;
  university?: string;
  graduationYear?: number | null;
  cgpa?: number | null;
  experienceYears?: number | null;
  preferredRole?: string;
  preferredLocation?: string;
  githubUrl?: string;
  linkedinUrl?: string;
  profileSummary?: string;
}

export interface StudentResponse {
  id: string;
  userId: string;
  email: string;
  fullName: string;
  phone: string | null;
  location: string | null;
  degree: string | null;
  university: string | null;
  graduationYear: number | null;
  cgpa: number | null;
  experienceYears: number | null;
  preferredRole: string | null;
  preferredLocation: string | null;
  githubUrl: string | null;
  linkedinUrl: string | null;
  profileSummary: string | null;
  skills: SkillResponse[];
  createdAt: string;
  updatedAt: string;
}

export interface ResumeSkillsResponse {
  fileName: string;
  count: number;
  skills: string[];
}

export interface MatchResponse {
  jobId: string;
  title: string;
  companyName: string;
  location: string | null;
  employmentType: string | null;
  minExperienceYears: number | null;
  degreeRequired: string | null;
  description: string;
  applyUrl: string | null;
  remote: boolean;
  matchScore: number;
  skillScore: number;
  roleScore: number;
  locationScore: number;
  experienceScore: number;
  matchedSkills: string[];
  missingSkills: string[];
  postedAt: string;
}
