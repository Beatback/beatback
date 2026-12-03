vec2 screenUV = gl_FragCoord.xy / vec2(viewWidth, viewHeight);

vec4 clipPos = vec4(screenUV * 2.0 - 1.0, 1.0, 1.0);
vec4 viewPos = gbufferProjectionInverse * clipPos;

viewPos /= viewPos.w;

vec3 viewDir = normalize(
    (gbufferModelViewInverse * vec4(normalize(viewPos.xyz), 0.0)).xyz
);

vec2 skyUV;

skyUV.x = atan(viewDir.z, viewDir.x) / (2.0 * 3.14159265) + 0.5;
skyUV.y = viewDir.y * 0.5 + 0.5;

vec3 block_color = texture2D(skyboxtex, (1 - skyUV)).rgb;