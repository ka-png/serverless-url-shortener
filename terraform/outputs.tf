output "api_base_url" {
  description = "Base URL for the API Gateway"
  value       = "${aws_api_gateway_stage.url_shortener.invoke_url}"
}

output "shorten_endpoint" {
  description = "POST endpoint to create short URLs"
  value       = "${aws_api_gateway_stage.url_shortener.invoke_url}/shorten"
}

output "redirect_endpoint" {
  description = "GET endpoint to redirect short codes"
  value       = "${aws_api_gateway_stage.url_shortener.invoke_url}/{shortCode}"
}

output "dynamodb_table_name" {
  description = "DynamoDB table name"
  value       = aws_dynamodb_table.url_mapping.name
}

output "ecr_repository_url" {
  description = "ECR repository URL for Docker image"
  value       = aws_ecr_repository.url_shortener.repository_url
}

output "lambda_create_arn" {
  description = "ARN of the create URL Lambda function"
  value       = aws_lambda_function.create_url.arn
}

output "lambda_redirect_arn" {
  description = "ARN of the redirect URL Lambda function"
  value       = aws_lambda_function.redirect_url.arn
}
