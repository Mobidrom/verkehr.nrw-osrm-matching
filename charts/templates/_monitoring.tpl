{{/* Namespace of the app workload. */}}
{{- define "osrm-matching.namespace" -}}
{{- .Values.mobibasechart.global.namespaceOverride | default .Release.Namespace -}}
{{- end -}}

{{/* Namespace of Prometheus / Grafana. */}}
{{- define "osrm-matching.monitoringNamespace" -}}
{{- required "monitoring.namespace must be set when serviceMonitor, grafanaDashboard or grafanaAlerts is enabled" .Values.monitoring.namespace -}}
{{- end -}}

{{/* Replaces the placeholders of the JSON files in files/. */}}
{{- define "osrm-matching.fillPlaceholders" -}}
{{- .content | replace "__NAMESPACE__" (include "osrm-matching.namespace" .root) | replace "__APP__" .root.Values.mobibasechart.global.appName -}}
{{- end -}}
