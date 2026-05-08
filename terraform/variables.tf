variable "aws_region" {
  description = "AWS region to deploy resources"
  type        = string
  default     = "ap-south-1"
}

variable "project_name" {
  description = "Project name used as prefix for all resources"
  type        = string
  default     = "url-shortener"
}

variable "table_name" {
  description = "DynamoDB table name"
  type        = string
  default     = "URLShortener"
}

variable "stage_name" {
  description = "API Gateway deployment stage name"
  type        = string
  default     = "prod"
}

variable "environment" {
  description = "Deployment environment"
  type        = string
  default     = "production"
}
